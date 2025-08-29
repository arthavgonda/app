package com.example.firestore

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.firestore.classes.Note
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {
    private val TAG = "MainActivity"

    private lateinit var editTextTitle: EditText
    private lateinit var editTextDescription: EditText
    private lateinit var saveButton: Button
    private lateinit var loadButton: Button
    private lateinit var textViewData: TextView
    private lateinit var editTextPriority: EditText

//    private lateinit var listener: ListenerRegistration
//    private lateinit var updateTitleButton: Button
//    private lateinit var deleteDescriptionButton: Button
//    private lateinit var deleteNoteButton: Button

    private val KEY_TITLE = "title"
    private val KEY_DESCRIPTION = "description"
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val docRef: DocumentReference = db.collection("NoteBook").document("My first Note")
    private val noteBookRef: CollectionReference = db.collection("NoteBook")
    private var lastResult: DocumentSnapshot? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        editTextTitle = findViewById(R.id.edit_text_title)
        editTextDescription = findViewById(R.id.edit_text_description)
//        saveButton = findViewById(R.id.button_save)
        saveButton = findViewById(R.id.add_button)
        loadButton = findViewById(R.id.load_button)
        textViewData = findViewById(R.id.textViewData)
//        updateTitleButton = findViewById(R.id.button_update_title)
//        deleteNoteButton = findViewById(R.id.delete_note)
//        deleteDescriptionButton = findViewById(R.id.button_delete_description)
        editTextPriority = findViewById(R.id.edit_text_priority)


        saveButton.setOnClickListener {
            saveNote()
        }

        loadButton.setOnClickListener {
            loadNotes()
        }

//        simpleFirestoreTest()

        executeTransaction()

//        updateTitleButton.setOnClickListener {
//            updateTitle()
//        }
//
//        deleteNoteButton.setOnClickListener {
//            deleteNote()
//        }
//
//        deleteDescriptionButton.setOnClickListener {
//            deleteDescription()
//        }
    }

    // this will show the current text stored inside firestore without clicking LOAD button
    // now even if we save new data, then also we do not have to click on LOAD as onStart function
    // will update oin real time
//    override fun onStart() {
//        super.onStart()
//
//        // it will load all the notes which we created and saved inside firestore
//        noteBookRef.whereGreaterThanOrEqualTo("priority",0) // this value is the threshold
//            // on how much we want to see if priority is less than the value it won't be displayed
//            // field names in your queries must exactly match the field names as they are stored in your Firestore documents.
//            .orderBy("priority", Query.Direction.DESCENDING)
//            .addSnapshotListener(this) { documentSnapshots, error ->
//            error?.let {
//                return@addSnapshotListener
//            }
//
//            documentSnapshots?.let {
//                var data = ""
//
//                for (documentSnapshot in it) {
//                    val note = documentSnapshot.toObject(Note::class.java)
//
//                    note.id = documentSnapshot.id
//                    val priority = note.priority
//                    val title = note.title
//                    val description = note.description
//
//                    data += "ID: " + note.id + "\n"+
//                        "Title: " + title + "\nDescription: " + description +
//                            "\nPriority: " + priority + "\n\n"
//                }
//                textViewData.text = data
//            }
//        }
//
//
//        // this returns a listener, we can use onStop but we can also use this inside parenthesis
//        // it automatically removes the listener
//        // it will only load the most recent note added in the cloud
////        docRef.addSnapshotListener(this) { document, error ->
////            error?.let {
////                return@addSnapshotListener
////            }
////
////            document?.let {
////                if (it.exists()) {
//////                    val title = it.getString(KEY_TITLE)
//////                    val description = it.getString(KEY_DESCRIPTION)
////                    // this will also work but since we are learning about how to store using classes
////                    val note = it.toObject(Note::class.java)
////
////                    textViewData.text =
////                        "Title : " + "${note?.title}\n" + "Description : " + "${note?.description}"
////                } else {
////                    textViewData.text = ""
////                    Toast.makeText(
////                        this@MainActivity,
////                        "Document does not exists",
////                        Toast.LENGTH_SHORT
////                    ).show()
////                }
////            }
////        }
//    }

    override fun onStart() {
        super.onStart()

        noteBookRef
            .orderBy("priority")
            .addSnapshotListener(this) { snapShotm, error ->
                error?.let {
                    return@addSnapshotListener
                }

                snapShotm?.let {
                    for(dc in it.documentChanges) {
                        val id = dc.document.id
                        val oldIndex = dc.oldIndex
                        val newIndex = dc.newIndex

                        when(dc.type) {
                            DocumentChange.Type.ADDED -> {
                                textViewData.append("\nAdded: $id"
                                        + "\nOld Index: $oldIndex"
                                        + "\nNew Index: $newIndex")
                            }

                            DocumentChange.Type.REMOVED -> {
                                textViewData.append("\nRemoved: $id"
                                        + "\nOld Index: $oldIndex"
                                        + "\nNew Index: $newIndex")
                            }

                            DocumentChange.Type.MODIFIED -> {
                                textViewData.append("\nModified: $id"
                                        + "\nOld Index: $oldIndex"
                                        + "\nNew Index: $newIndex")
                            }

                            // if we remove, add or modify document from firestore then also the message will be displayed
                        }
                    }
                }
        }
    }

//    override fun onStop() {
//        super.onStop()
//        listener.remove()
//    }

    private fun saveNote() {
        val title = editTextTitle.text.toString()
        val description = editTextDescription.text.toString()

        if (editTextPriority.text.toString().isEmpty()) {
            editTextPriority.setText("0")
        }

        val priority = editTextPriority.text.toString().trim().toInt()

//        val note = mutableMapOf<String, Any>()
//        note.put(KEY_TITLE, title)
//        note.put(KEY_DESCRIPTION, description)
        // this will also work 100% but we are trying to learn about how we can save using classes
        val note = Note(title, description,priority)

        //this is responsible for storing in firebase
        //docRef.set(note)
        noteBookRef.add(note)
            //docRef is for a document if we want to save entire note we will uyse NoteBookRef
            // set is used for documnet for note we use add
            .addOnSuccessListener {
                Toast.makeText(this@MainActivity,"Note added",Toast.LENGTH_SHORT).show()
            }.addOnFailureListener {
                Toast.makeText(this@MainActivity,"Failed to add note", Toast.LENGTH_SHORT).show()
            }
    // this db is the reference to our firestore database
    }

    //load data from firebase db
//    private fun loadData() {
//        docRef.get()
//            .addOnSuccessListener { document ->
//                if(document.exists()) {
//                val title = document.getString(KEY_TITLE)
//                val description = document.getString(KEY_DESCRIPTION)
//
////                val note = mutableMapOf<String, Any>()
////                note.put(KEY_TITLE, title!!)
////                note.put(KEY_DESCRIPTION, description!!)
//
//                textViewData.text = "Title : " + "$title\n" + "Description : " + "${description}"
//                } else {
//                    Toast.makeText(this@MainActivity, "Document does not exists", Toast.LENGTH_SHORT).show()
//                }
//            }.addOnFailureListener {
//                Toast.makeText(this@MainActivity,"Failed to load data", Toast.LENGTH_SHORT).show()
//            }
//    }
//
//    private fun updateTitle() {
//        val title = editTextTitle.text.toString()
//
//
//        val note = mutableMapOf<String, Any>()
//        note[KEY_TITLE] = title
//
//        docRef.set(note, SetOptions.merge())
//        // we will then click on update button!
//
////        val title = editTextTitle.text.toString()
////        val note = mutableMapOf<String, Any>()
////        note[KEY_TITLE] = title
////        docRef.set(note) now if we only add this much nothing much will happen!
////        if we want to only update the description that will hot happen!
////        We want if description is not given it shouldn't be overridden
////        just update what is required
//    }


//    private fun deleteNote() {
//        docRef.delete()
//    }
//
//    private fun deleteDescription() {
//        val note = mutableMapOf<String, Any>()
//        note.put(KEY_DESCRIPTION, FieldValue.delete())
//        docRef.update(note)
//    }

//    private fun loadNotes() {
//        val task1 = noteBookRef.whereLessThan("priority", 5)
//            // firestore query do not have a or operator  eg all queries where value is 2 or 5
//            // we have to make two separate queries and and merge them
//            .orderBy("priority")
//            .get()
//
//        val task2 = noteBookRef.whereGreaterThan("priority",2)
//            .orderBy("priority")
//            .get()
//
//        //now we have two independent queries but we do not know which will finsih first
//
//        val allTask: Task<List<QuerySnapshot>> = Tasks.whenAllSuccess(task1, task2)
//
//        allTask.addOnSuccessListener { querySnapshots ->
//            val notes = mutableListOf<Note>()
//            for (querySnapshot in querySnapshots) {
//                for (documentSnapshot in querySnapshot) {
//                    val note = documentSnapshot.toObject(Note::class.java)
//                    note.id = documentSnapshot.id
//                    notes.add(note)
//                }
//            }
//            // Sort by priority since we merged two queries
//            notes.sortBy { it.priority }
//
//            // Build display string
//            val data = notes.joinToString("\n\n") { note ->
//                "ID: ${note.id}\nTitle: ${note.title}\nDescription: ${note.description}\nPriority: ${note.priority}"
//            }
//
//            textViewData.text = data
//        }
//
//    }


//    Pagination means breaking a large set of results into smaller chunks (“pages”) and loading them one at a time instead of all at once.
//
//    Why we use it
//    Large queries can be slow and use a lot of memory.
//
//    Users rarely need all results at once.
//
//    Improves performance and user experience.

    private fun loadNotes() {
        var query = noteBookRef.orderBy("priority").limit(3)

        if (lastResult != null) {
            // Continue after the last loaded document
            query = noteBookRef
                .orderBy("priority")
                .startAfter(lastResult as DocumentSnapshot) // now it means that start from the given id
                //.startAt(3, "Aa") // it means priority must be greater or equal to 3
                // if If priority == 3, then title must be ≥ "Aa"
                .limit(3)// this is telling that display only 3 values
        }
        // this is basically how pagination worrks for some weird reasons the db is not working but this code is 100% correct
        query.get()
            .addOnSuccessListener {
                query.orderBy("priority")
                    .get()
                    .addOnSuccessListener {
                        var data = ""
                        for (queryDocument in it) {
                            val note = queryDocument.toObject(Note::class.java)
                            note.id = queryDocument.id

                            val title = note.title
                            val description = note.description
                            val priority = note.priority
                            val id = note.id
                            data += "Title: " + title +
                                    "\nDescription: " + description +
                                    "\nPriority: " + priority +
                                    "\nID: "+id+
                                    "_________________________________________\n\n"
                        }
                        if(it.size() > 0) {
                            textViewData.append(data)
                            lastResult = it.documents[it.size() - 1]
                        }
                    }
            }
    }

    private fun executeTransaction() {
//        A transaction is more powerful.
//
//        It guarantees atomicity (all-or-nothing) plus it allows reads + conditional updates safely in concurrent scenarios.

//        Instagram "likes" Example
//        If we just batched: insert into Likes + increment likeCount → race conditions could occur if two batches hit together.
//
//        With a transaction: the system re-reads the latest likeCount before committing, so even if 100 people like at the same time, the count updates correctly.

        db.runTransaction {
            val documentRef = noteBookRef.document("New Note")
            val snapShot = it.get(documentRef)
            val newPriority = snapShot.getLong("priority")?.plus(1)
            it.update(documentRef,"priority",newPriority)
        }
    //        A batch is just a group of operations sent together.
//
//        They may or may not succeed as one unit depending on the system.
        /*
        val doc1 = noteBookRef.document("New Note")

        val batch = db.batch()
        batch.set(doc1, Note("New Note", "New Description", 1))


        val doc2 = noteBookRef.document("Non Existing Document") if the docuemnt dopes not exisr it will throw exception
        val doc2 = noteBookRef.document("233OpQqtVAio9t9yklFl")
        batch.update(doc2,"title","updated Note")


        val doc3 = noteBookRef.document("233OpQqtVAio9t9yklFl")
        batch.delete(doc3)


        val doc4 = noteBookRef.document()
        batch.set(doc4, Note("Added Note", "Added Description", 1))


        batch.commit().addOnFailureListener {
            textViewData.text = it.toString()
        }

        */
    }
}