package com.oasis.exam;

import java.util.List;

public final class QuestionBank {
    private QuestionBank() {
    }

    public static List<Question> getJavaExamQuestions() {
        return List.of(
                new Question(
                        1, "JVM & Basics",
                        "Which component of the Java platform is responsible for executing compiled bytecode?",
                        new String[]{"JDK (Java Development Kit)", "JVM (Java Virtual Machine)", "javac Compiler", "Javadoc Tool"},
                        1
                ),
                new Question(
                        2, "OOP Concepts",
                        "Which OOP principle allows a subclass to provide a specific implementation of a method declared in its superclass?",
                        new String[]{"Encapsulation", "Abstraction", "Method Overriding", "Method Overloading"},
                        2
                ),
                new Question(
                        3, "Data Types",
                        "What is the size of the 'int' primitive data type in Java?",
                        new String[]{"16 bits", "32 bits", "64 bits", "Platform-dependent"},
                        1
                ),
                new Question(
                        4, "Keywords",
                        "Which keyword prevents a class from being subclassed in Java?",
                        new String[]{"static", "private", "abstract", "final"},
                        3
                ),
                new Question(
                        5, "Collections",
                        "Which collection class does NOT allow duplicate elements and stores items in no guaranteed order?",
                        new String[]{"ArrayList", "LinkedList", "HashSet", "Vector"},
                        2
                ),
                new Question(
                        6, "Strings",
                        "Why are String objects considered immutable in Java?",
                        new String[]{
                                "Their internal value cannot be changed after creation",
                                "They cannot be assigned to another reference",
                                "They are stored only on the stack",
                                "They cannot be passed to methods"
                        },
                        0
                ),
                new Question(
                        7, "Exceptions",
                        "Which block always executes after a try-catch block, regardless of whether an exception was thrown?",
                        new String[]{"throw", "throws", "finally", "default"},
                        2
                ),
                new Question(
                        8, "Inheritance",
                        "How does Java support multiple inheritance of type?",
                        new String[]{
                                "Extending multiple classes directly",
                                "Implementing multiple interfaces",
                                "Using the 'super' keyword multiple times",
                                "Declaring all methods static"
                        },
                        1
                ),
                new Question(
                        9, "Concurrency",
                        "Which method actually starts a new thread of execution in Java?",
                        new String[]{"run()", "execute()", "begin()", "start()"},
                        3
                ),
                new Question(
                        10, "Interfaces",
                        "Since Java 8, what can an interface include in addition to abstract methods?",
                        new String[]{
                                "Constructors",
                                "Instance fields",
                                "Default and static methods",
                                "Finalizers"
                        },
                        2
                )
        );
    }
}
