fun also(param: Int): Int {
    return (param + param).also {
        println(it)
    }.plus(10)
}
