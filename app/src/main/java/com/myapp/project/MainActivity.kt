package com.myapp.project

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.widget.AppCompatEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import android.util.Log

class MainActivity : AppCompatActivity() {
    lateinit var email:AppCompatEditText
    lateinit var pass:AppCompatEditText
    lateinit var login:Button
    lateinit var signUp: Button
    lateinit var forgotPass:Button
    var auth=FirebaseAuth.getInstance()
    var loadingdialog:LoadingDialog=LoadingDialog(this@MainActivity)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        register()

        login.setOnClickListener {
            val userEmail=email.text.toString()
            var userPass=pass.text.toString()

            loadingdialog.startLoading()

            signInFirebase(userEmail,userPass)

        }
        signUp.setOnClickListener {
            val i=Intent(this,SignUp::class.java)
            startActivity(i)
        }

        forgotPass.setOnClickListener {
            val i=Intent(this,ForgotPassword::class.java)
            startActivity(i)
        }
    }

    private fun signInFirebase(mailUser: String, passUser: String) {

        auth.signInWithEmailAndPassword(mailUser, passUser)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {

                    val userId = auth.currentUser?.uid
                    if (userId == null) {
                        loadingdialog.dismissDialog()
                        return@addOnCompleteListener
                    }
                    val reference = FirebaseDatabase.getInstance().getReference("Users")
                        reference.get()
                        .addOnSuccessListener { snapshot ->
                            if (snapshot.exists()) {
                                var userFound = false
                                for (child in snapshot.children) {
                                    val userInfo = child.getValue(User::class.java)
                                    if (userInfo != null && userInfo.email == mailUser) {
                                        userFound = true
                                        loadingdialog.dismissDialog()

                                        val i = Intent(this, MainPage::class.java)
                                        i.putExtra("UserInfo", userInfo) // User must implement Serializable or Parcelable
                                        startActivity(i)
                                        finish()
                                        break
                                    }
                                }
                                if (!userFound) {
                                    loadingdialog.dismissDialog()
                                }
                            } else {
                                loadingdialog.dismissDialog()
                             }
                        }
                        .addOnFailureListener { exception ->
                            loadingdialog.dismissDialog()
                         }

                } else {
                    loadingdialog.dismissDialog()
                 }
            }
    }


    private fun searchUser(emailOftheUser:String):User
    {
        var temp=User()
        val reference= FirebaseDatabase.getInstance()
        reference.getReference("Users").addListenerForSingleValueEvent(object :
            ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for(d in snapshot.children)
                {
                    val answer=d.getValue(User::class.java)
                    if(answer!!.email==emailOftheUser)
                    {
                        temp=answer
                        break
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
            }

        })
        return temp
    }
    private fun register()
    {
        email=findViewById<AppCompatEditText>(R.id.emailText)
        pass=findViewById<AppCompatEditText>(R.id.passwordText)
        login=findViewById<Button>(R.id.btnLogin)
        signUp=findViewById<Button>(R.id.btnSignUp)
        forgotPass=findViewById<Button>(R.id.btnForgot)
    }

    override fun onStart() {
        super.onStart()

        var user=auth.currentUser
        if(user!=null)
        {

            loadingdialog.startLoading()
            val i =Intent(this,MainPage::class.java)
            val reference= FirebaseDatabase.getInstance()
            reference.getReference("Users").addListenerForSingleValueEvent(object :
                ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for(d in snapshot.children)
                    {
                        val answer=d.getValue(User::class.java)
                        if(answer!!.email==user.email)
                        {
                            loadingdialog.dismissDialog()
                            i.putExtra("UserInfo",answer)
                            startActivity(i)
                        }
                    }
                }
                override fun onCancelled(error: DatabaseError) {
                }

            })

        }
    }

}