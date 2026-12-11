fun function(param: Int): Int {

    fun local(param: Int): Int {
        return param + param
    }

    return local(1) + local(2)
}
