package IntegrationTest;

import data_access.FilePlayerDataAccessObject;
import entity.Player;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class FilePlayerDataAccessObjectTest {

    @Test
    void testSaveAndReloadPlayer() throws Exception {
        Path file = Files.createTempFile("players-test", ".txt");

        try {
            FilePlayerDataAccessObject dao =
                    new FilePlayerDataAccessObject(file.toString());

            Player player = new Player("67", 0);
            player.updateBestTime(45000);
            dao.save(player);

            FilePlayerDataAccessObject reloadedDao =
                    new FilePlayerDataAccessObject(file.toString());

            assertTrue(reloadedDao.existsByName("67"));
            assertEquals(45000,
                    reloadedDao.get("67").getBestTime());
            assertEquals(0, reloadedDao.get("67").getId());
        }
        finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void testPlayerWithoutBestTime() throws Exception {
        Path file = Files.createTempFile("players-test", ".txt");

        try {
            FilePlayerDataAccessObject dao =
                    new FilePlayerDataAccessObject(file.toString());

            dao.save(new Player("Michael", 1));

            FilePlayerDataAccessObject reloadedDao =
                    new FilePlayerDataAccessObject(file.toString());

            assertTrue(reloadedDao.existsByName("Michael"));
            assertEquals(-1,
                    reloadedDao.get("Michael").getBestTime());
        }
        finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void testUpdatedBestTimeIsPersisted() throws Exception {
        Path file = Files.createTempFile("players-test", ".txt");

        try {
            FilePlayerDataAccessObject dao =
                    new FilePlayerDataAccessObject(file.toString());

            Player player = new Player("Romina", 2);
            player.updateBestTime(50);
            dao.save(player);

            player.updateBestTime(30);
            dao.save(player);

            FilePlayerDataAccessObject reloadedDao =
                    new FilePlayerDataAccessObject(file.toString());

            assertEquals(30,
                    reloadedDao.get("Romina").getBestTime());
        }
        finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void testCorruptedFileData() throws Exception {
        Path file = Files.createTempFile("players-corrupted", ".txt");

        try {
            Files.writeString(file, "Yoon\tinvalid\t45000");

            assertThrows(IllegalArgumentException.class,
                    () -> new FilePlayerDataAccessObject(file.toString()));
        }
        finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void testCreatesFileWhenMissing() throws Exception {
        Path directory = Files.createTempDirectory("players-test");
        Path file = directory.resolve("players.txt");

        try {
            assertFalse(Files.exists(file));

            FilePlayerDataAccessObject dao =
                    new FilePlayerDataAccessObject(file.toString());

            assertTrue(Files.exists(file));
            assertEquals(0, Files.size(file));
            assertFalse(dao.existsByName("Hanaei"));
        }
        finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }

    @Test
    void testNextPlayerId() throws Exception {
        Path file = Files.createTempFile("players-test", ".txt");

        try {
            FilePlayerDataAccessObject dao =
                    new FilePlayerDataAccessObject(file.toString());

            assertEquals(0, dao.getNextPlayerId());

            dao.save(new Player("Michelle", 2));
            dao.save(new Player("Thea", 5));

            assertEquals(6, dao.getNextPlayerId());
        }
        finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void testCurrentUsername() throws Exception {
        Path file = Files.createTempFile("players-test", ".txt");

        try {
            FilePlayerDataAccessObject dao =
                    new FilePlayerDataAccessObject(file.toString());

            assertNull(dao.getCurrentUsername());

            dao.setCurrentUsername("Akisame");

            assertEquals("Akisame", dao.getCurrentUsername());

            FilePlayerDataAccessObject reloaded =
                    new FilePlayerDataAccessObject(file.toString());

            assertNull(reloaded.getCurrentUsername());
        }
        finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void testInvalidRecordAndBlankLine() throws Exception {
        Path file = Files.createTempFile("players-test", ".txt");

        try {
            Files.writeString(file, "\nMitchel\t2\t45000\n\n");

            FilePlayerDataAccessObject dao =
                    new FilePlayerDataAccessObject(file.toString());

            assertTrue(dao.existsByName("Mitchel"));
            assertEquals(2, dao.get("Mitchel").getId());

            Files.writeString(file, "Mitchel\t2");

            assertThrows(IllegalArgumentException.class,
                    () -> new FilePlayerDataAccessObject(file.toString()));
        }
        finally {
            Files.deleteIfExists(file);
        }
    }

}
