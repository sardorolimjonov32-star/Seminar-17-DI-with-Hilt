package com.example.sem16.domain

/** Small plain-Kotlin examples used to compare manual dependency injection with Hilt. */
interface Engine { fun start(): String }
class PetrolEngine : Engine { override fun start() = "Petrol engine started" }
class BrokenEngine : Engine { override fun start() = "Engine failed" }
class FakeEngine : Engine { override fun start() = "Fake engine started" }
class HardCar { private val engine: Engine = PetrolEngine(); fun drive() = engine.start() }
class Car(private val engine: Engine) { fun drive() = engine.start() }

class A @javax.inject.Inject constructor(val b: B)
class B @javax.inject.Inject constructor(val c: C)
class C @javax.inject.Inject constructor() { init { println("created C") } }

/** Manual container example; in the Hilt app these objects are provided by modules instead. */
class AppContainer {
    val logger: Logger = LogcatLogger()
    val engine: Engine = PetrolEngine()
    val car: Car = Car(engine)
}
