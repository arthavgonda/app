package com.example.firestore.classes

import com.google.firebase.firestore.Exclude

data class Note(val title: String, val description: String, val priority: Int) {
    constructor(): this("", "",0) //public default constructor

    // if you want to change just by changeing the parameter it will change but only the new values
    // which are being added the old values will have the same field
    @Exclude
    var id: String = "" // if we do this we are saying that exclude id in firestore db
}