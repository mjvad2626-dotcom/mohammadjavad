package com.mja.quiz

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import java.time.LocalDate

class MainActivity : Activity() {
    private val requestCodeGoogle = 7102
    private var auth: FirebaseAuth? = null
    private var db: FirebaseFirestore? = null
    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private lateinit var content: TextView
    private var questions = emptyList<Map<String, Any>>()
    private var questionIndex = 0
    private var score = 0
    private var answered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseApp.getApps(this).isNotEmpty()) {
            auth = FirebaseAuth.getInstance()
            db = FirebaseFirestore.getInstance()
        }
        showHome()
    }

    private fun showHome() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(28), dp(22), dp(20))
            setBackgroundColor(Color.rgb(7, 14, 31))
        }
        val brand = label("MJA", 34, Color.rgb(67, 157, 255), true)
        val title = label("QUIZ", 22, Color.WHITE, true)
        val subtitle = label("چالش روزانه دانستنی‌های جهان", 15, Color.LTGRAY, false)
        status = label("برای شروع وارد حساب گوگل شوید", 14, Color.rgb(180, 195, 220), false)
        content = label("هر روز ۵۰ پرسش چهارگزینه‌ای جدید", 17, Color.WHITE, true)
        root.addView(brand)
        root.addView(title)
        root.addView(subtitle)
        root.addView(content, LinearLayout.LayoutParams(-1, dp(110)))
        root.addView(status)
        root.addView(button("ورود با حساب گوگل") { signIn() })
        root.addView(button("دریافت آزمون امروز") { loadDailyQuiz() })
        root.addView(button("خروج از حساب") { signOut() })
        setContentView(root)
        refreshAccount()
    }

    private fun signIn() {
        if (auth == null) {
            toast("اتصال حساب گوگل هنوز راه‌اندازی نشده است؛ فایل تنظیمات پروژه لازم است.")
            return
        }
        val webClientId = getString(R.string.default_web_client_id)
        if (webClientId.isBlank()) {
            toast("برای فعال‌شدن ورود گوگل، تنظیمات اختصاصی پروژه باید اضافه شود.")
            return
        }
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()
        @Suppress("DEPRECATION")
        startActivityForResult(GoogleSignIn.getClient(this, options).signInIntent, requestCodeGoogle)
    }

    @Deprecated("Google Sign-In activity result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != requestCodeGoogle || resultCode != RESULT_OK || data == null) return
        try {
            @Suppress("DEPRECATION")
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = task.getResult(com.google.android.gms.common.api.ApiException::class.java)
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            auth?.signInWithCredential(credential)?.addOnCompleteListener { result ->
                if (result.isSuccessful) {
                    refreshAccount()
                    toast("ورود با موفقیت انجام شد")
                } else toast("ورود انجام نشد: ${result.exception?.localizedMessage ?: "خطای نامشخص"}")
            }
        } catch (e: Exception) {
            toast("ورود گوگل ناموفق بود: ${e.localizedMessage}")
        }
    }

    private fun refreshAccount() {
        val user = auth?.currentUser
        status.text = if (user == null) "برای شروع وارد حساب گوگل شوید" else "وارد شده: ${user.displayName ?: user.email}"
    }

    private fun signOut() {
        auth?.signOut()
        refreshAccount()
    }

    private fun loadDailyQuiz() {
        val user = auth?.currentUser
        if (user == null) {
            toast("ابتدا با حساب گوگل وارد شوید")
            return
        }
        val date = LocalDate.now().toString()
        db?.collection("daily_quizzes")?.document(date)?.get()
            ?.addOnSuccessListener { doc ->
                val list = doc.get("questions") as? List<Map<String, Any>>
                if (list.isNullOrEmpty()) {
                    toast("آزمون امروز هنوز روی سرور منتشر نشده است")
                } else {
                    questions = list.take(50)
                    questionIndex = 0
                    score = 0
                    showQuestion()
                }
            }?.addOnFailureListener { toast("خطا در دریافت آزمون؛ اتصال اینترنت را بررسی کنید") }
            ?: toast("پایگاه داده آنلاین هنوز تنظیم نشده است")
    }

    private fun showQuestion() {
        if (questionIndex >= questions.size) {
            content.text = "آزمون تمام شد! امتیاز شما: $score از ${questions.size}"
            db?.collection("users")?.document(auth?.currentUser?.uid ?: return)
                ?.collection("daily_results")?.document(LocalDate.now().toString())
                ?.set(mapOf("score" to score, "total" to questions.size, "completedAt" to System.currentTimeMillis()))
            return
        }
        val q = questions[questionIndex]
        val options = q["options"] as? List<*> ?: emptyList<Any>()
        answered = false
        content.text = "سؤال ${questionIndex + 1} از ${questions.size}\n\n${q["question"] ?: "بدون متن"}"
        options.take(4).forEachIndexed { index, option ->
            root.addView(button(option.toString()) {
                if (answered) return@button
                answered = true
                val correct = (q["correctIndex"] as? Number)?.toInt() ?: -1
                if (index == correct) score++
                toast(if (index == correct) "پاسخ درست" else "پاسخ نادرست")
                questionIndex++
                showQuestion()
            })
        }
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean) = TextView(this).apply {
        this.text = text
        textSize = size.toFloat()
        setTextColor(color)
        gravity = Gravity.CENTER
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(8), dp(8), dp(8), dp(8))
    }

    private fun button(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        isAllCaps = false
        textSize = 15f
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(24, 105, 210))
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-1, dp(54)).apply {
            topMargin = dp(8)
        }
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
