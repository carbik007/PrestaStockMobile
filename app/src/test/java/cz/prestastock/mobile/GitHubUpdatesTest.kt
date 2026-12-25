package cz.prestastock.mobile
import org.junit.Assert.*
import org.junit.Test

class GitHubUpdatesTest {
    @Test fun comparesNumericVersions() {
        assertTrue(GitHubUpdates.isNewer("2.0.21", "2.0.20"))
        assertTrue(GitHubUpdates.isNewer("2.0.100", "2.0.99"))
        assertTrue(GitHubUpdates.isNewer("3.0.0", "2.9.9"))
        assertFalse(GitHubUpdates.isNewer("2.0.20", "2.0.20"))
        assertFalse(GitHubUpdates.isNewer("2.0.9", "2.0.20"))
        assertFalse(GitHubUpdates.isNewer("2.0.21-beta", "2.0.20"))
    }
}
