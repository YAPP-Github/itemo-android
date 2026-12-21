import org.gradle.api.JavaVersion

/** 모든 모듈이 공유하는 SDK / JVM 설정. 값을 바꿀 때는 여기만 수정한다. */
object ProjectConfig {
    const val COMPILE_SDK = 37
    const val MIN_SDK = 28
    const val TARGET_SDK = 37

    // Android 모듈과 JVM 모듈이 서로 의존하므로 반드시 같은 버전을 쓴다.
    val JAVA_VERSION = JavaVersion.VERSION_11
}
