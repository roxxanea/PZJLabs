package ua.kpi.comsys.dop;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NotificationProcessorTest {
    private final NotificationProcessor processor = new NotificationProcessor();

    @Test
    void processesTextMessage() {
        assertEquals("""
                Notification: TEXT
                From: Olena
                Message:
                Hello!""", processor.process(new TextMsg("Olena", "Hello!")));
    }

    @Test
    void processesImageMessage() {
        assertEquals("""
                Notification: IMAGE
                From: Andrii
                URL: https://example.com/photo.png (512 KB)""",
                processor.process(new ImageMsg("Andrii", "https://example.com/photo.png", 512)));
    }

    @Test
    void processesAudioMessage() {
        assertEquals("""
                Notification: AUDIO
                From: Maksym
                Duration: 35 seconds""",
                processor.process(new AudioMsg("Maksym", 35)));
    }

    @Test
    void rejectsNullNotification() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> processor.process(null));
        assertEquals("Notification cannot be null", ex.getMessage());
    }

    @Test
    void rejectsInvalidTextMessage() {
        assertThrows(IllegalArgumentException.class, () -> new TextMsg(null, "Hello"));
        assertThrows(IllegalArgumentException.class, () -> new TextMsg(" ", "Hello"));
        assertThrows(IllegalArgumentException.class, () -> new TextMsg("Olena", null));
        assertThrows(IllegalArgumentException.class, () -> new TextMsg("Olena", "  "));
    }

    @Test
    void rejectsInvalidImageMessage() {
        assertThrows(IllegalArgumentException.class, () -> new ImageMsg(null, "url", 1));
        assertThrows(IllegalArgumentException.class, () -> new ImageMsg("A", " ", 1));
        assertThrows(IllegalArgumentException.class, () -> new ImageMsg("A", null, 1));
        assertThrows(IllegalArgumentException.class, () -> new ImageMsg("A", "url", 0));
        assertThrows(IllegalArgumentException.class, () -> new ImageMsg("A", "url", -1));
    }

    @Test
    void rejectsInvalidAudioMessage() {
        assertThrows(IllegalArgumentException.class, () -> new AudioMsg(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new AudioMsg(" ", 1));
        assertThrows(IllegalArgumentException.class, () -> new AudioMsg("Maksym", 0));
        assertThrows(IllegalArgumentException.class, () -> new AudioMsg("Maksym", -1));
    }
}
