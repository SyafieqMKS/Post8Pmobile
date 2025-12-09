package com.afiq220.prak8

data class Book(
    var id: String = "",
    var title: String = "",
    var deadline: String = "",
    var description: String = "",
    var done: Boolean = false
) {

    fun toMap(): Map<String, Any> {
        return hashMapOf(
            "id" to id,
            "title" to title,
            "deadline" to deadline,
            "description" to description,
            "done" to done
        )
    }

    fun copyWith(
        id: String = this.id,
        title: String = this.title,
        deadline: String = this.deadline,
        description: String = this.description,
        done: Boolean = this.done
    ): Book {
        return Book(id, title, deadline, description, done)
    }
}