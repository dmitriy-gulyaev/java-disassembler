fun function(outer: Int): Int {

    fun local(param: Int): Int {
        return param + outer
    }

    return local(1) + local(2)
}
