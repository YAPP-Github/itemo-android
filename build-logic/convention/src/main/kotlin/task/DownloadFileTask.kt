package task

import java.io.File
import java.net.URI
import java.security.MessageDigest
import java.util.HexFormat
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction

/**
 * [url]의 파일을 다운로드 받아 [destination]에 저장한다.
 *
 * - size가 커서 git에 올리지 않는 파일에 사용한다.
 * - 이미 받은 파일의 sha256 값이 [sha256]과 같으면 다시 받지 않는다.
 */
abstract class DownloadFileTask : DefaultTask() {
    @get:Input
    abstract val url: Property<String>

    @get:Input
    abstract val sha256: Property<String>

    @get:OutputFile
    abstract val destination: RegularFileProperty

    @TaskAction
    fun download() {
        // 1. 이미 다운로드 받으려는 파일이 존재하고, SHA256 값도 동일하다면 download process skip.
        val file = destination.get().asFile
        if (file.exists() && sha256Of(file) == sha256.get()) return

        // - 최종 저장할 폴더가 없다면 미리 생성.
        file.parentFile.mkdirs()

        // 2. 파일이 없거나 SHA256 값이 다르다면 다운로드 받아서 임시 폴더에 저장.
        // - 임시 폴더 내 파일 위치
        val downloadedFile = File(temporaryDir, file.name)
        // - url에서 파일을 다운로드 받는다.
        URI(url.get()).toURL().openStream().use { input ->
            downloadedFile.outputStream().use { input.copyTo(it) }
        }

        val sha256OfDownloadedFile = sha256Of(downloadedFile)
        // - 다운로드 받은 파일의 sha256과 코드에서 지정한 값이 다르다면 실패 처리.
        if (sha256OfDownloadedFile != sha256.get()) {
            // - 다운로드 받은 파일 제거.
            downloadedFile.delete()
            throw GradleException(
                "${file.name} fingerprint not same. " +
                    "expected=${sha256.get()}, actual=$sha256OfDownloadedFile"
            )
        }

        // 3. 문제 없다면 요청 시 사용한 destination file location으로 copy.
        downloadedFile.copyTo(file, overwrite = true)
        // - downloaded file 제거.
        downloadedFile.delete()
    }

    /**
     * @return [file]의 sha256 값.
     */
    private fun sha256Of(file: File): String {
        // sha256 계산기 준비.
        val digest = MessageDigest.getInstance("SHA-256")

        file.inputStream().use { input ->
            // 파일을 DEFAULT_BUFFER_SIZE 이하로 나눠 읽으면서, 계산기에 update 함.
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }

        // 읽어들인 내용으로 sha256 값을 계산함. (32 bytes)
        val sha256Bytes = digest.digest()
        // 16진수 문자열로 변환함.
        return HexFormat.of().formatHex(sha256Bytes)
    }
}
