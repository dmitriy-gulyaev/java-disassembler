fun nullable(param: String?): Int {
    return param?.length ?: 100
}

fun nonNullable(param: String): Int {
    return param.length
}