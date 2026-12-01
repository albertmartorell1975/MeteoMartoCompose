plugins {
    `kotlin-dsl`
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(libs.pitest.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("jvmPitest") {
            id = "meteomarto.jvm.pitest"
            implementationClass =
                "com.martorell.albert.meteomartocompose.gradleplugins.JvmPitestConventionPlugin"
        }
    }
}
