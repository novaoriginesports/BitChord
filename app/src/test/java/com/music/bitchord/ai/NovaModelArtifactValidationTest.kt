package com.music.bitchord.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NovaModelArtifactValidationTest {
    private fun artifact(
        id: String = "nova-small-q4",
        url: String = "https://huggingface.co/example/model/resolve/main/model.gguf",
        expectedBytes: Long = 1_000_000L,
        sha256: String = "a".repeat(64),
    ) = NovaModelArtifact(
        id = id,
        url = url,
        expectedBytes = expectedBytes,
        sha256 = sha256,
        license = "Apache-2.0",
    )

    @Test
    fun acceptsValidHttpsArtifact() {
        assertNull(validateNovaModelArtifact(artifact()))
    }

    @Test
    fun rejectsPathTraversalInModelId() {
        assertEquals(
            "Invalid model identifier.",
            validateNovaModelArtifact(artifact(id = "../outside")),
        )
    }

    @Test
    fun rejectsClearTextHttpUrl() {
        assertEquals(
            "Model downloads require a valid HTTPS URL without embedded credentials.",
            validateNovaModelArtifact(artifact(url = "http://example.com/model.gguf")),
        )
    }

    @Test
    fun rejectsMalformedOrCredentialBearingUrl() {
        assertEquals(
            "Model downloads require a valid HTTPS URL without embedded credentials.",
            validateNovaModelArtifact(artifact(url = "https://user:secret@example.com/model.gguf")),
        )
    }

    @Test
    fun rejectsNonPositiveExpectedSize() {
        assertEquals(
            "A valid model size and SHA-256 checksum are required.",
            validateNovaModelArtifact(artifact(expectedBytes = 0L)),
        )
    }

    @Test
    fun rejectsMalformedSha256() {
        assertEquals(
            "A valid model size and SHA-256 checksum are required.",
            validateNovaModelArtifact(artifact(sha256 = "not-a-checksum")),
        )
    }
}
