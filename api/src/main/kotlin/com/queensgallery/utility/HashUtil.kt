package com.queensgallery.utility

import org.mindrot.jbcrypt.BCrypt

fun String?.bcryptHash(): String {
    return BCrypt.hashpw(this, BCrypt.gensalt())
}

infix fun String?.bcryptValidate(hashedPassword: String?): Boolean {
    return BCrypt.checkpw(this!!, hashedPassword)
}
