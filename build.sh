export JAVA_HOME=/home/dima/tools/jdk/jdk-21.0.2/
clear
mvn clean install
mvn exec:java -Dexec.mainClass="com.example.utils.MakeExamples"
mvn exec:java -Dexec.mainClass="com.example.utils.MakeIndex"
