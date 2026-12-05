fun function(
    param1: Int,
    param2: Int = 200,
    param3: Int = 300
): Int {
    return param1 + param2 + param3
}

fun using1And2Parameters() {
    function(1000, 2000)
}

fun using1And3Parameters() {
    function(1000, param3 = 3000)
}