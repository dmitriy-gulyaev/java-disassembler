fun String.quoted(): String {
    return "\"" + this + "\""
}

fun usage(input: String): String {
    return input.quoted()
}