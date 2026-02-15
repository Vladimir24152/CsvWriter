package org.writer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.writer.model.Example;
import org.writer.model.Months;
import org.writer.model.Person;
import org.writer.model.Student;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


@DisplayName("Тесты для CsvWritable")
class CsvWritableTest {

    private CsvWritable csvWritable;

    private Person validPerson;

    private Student validStudent;

    @TempDir
    Path testDir;

    @BeforeEach
    void setUp(){
        csvWritable = new CsvWritable();

        validPerson = Person.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .dayOfBirth(1)
                .monthOfBirth(Months.JANUARY)
                .yearOfBirth(2000)
                .build();
    }

    @Test
    @DisplayName("Должен выбросить исключение при отсутствии списка данных")
    void whenDataIsNullThenShouldThrowIllegalArgumentException() {
        String message = assertThrows(IllegalArgumentException.class,() -> csvWritable.writeToFile(null, "test")).getMessage();
        assertEquals("Отсутствует список данных",message);
    }

    @Test
    @DisplayName("Должен выбросить исключение при пустом списке данных")
    void whenDataIsEmptyThenShouldThrowIllegalArgumentException() {
        String message = assertThrows(IllegalArgumentException.class,() -> csvWritable.writeToFile(new ArrayList<>(), "test")).getMessage();
        assertEquals("Список данных пуст",message);
    }

    @Test
    @DisplayName("Должен выбросить исключение если имя файла null")
    void whenFileNameIsNullThenShouldThrowIllegalArgumentException() {
        String message = assertThrows(IllegalArgumentException.class,() -> csvWritable.writeToFile(List.of(validPerson), null)).getMessage();
        assertEquals("Отсутствует имя файла",message);
    }

    @Test
    @DisplayName("Должен выбросить исключение если имя файла пустое")
    void whenFileNameIsEmptyThenShouldThrowIllegalArgumentException() {
        String message = assertThrows(IllegalArgumentException.class,() -> csvWritable.writeToFile(List.of(validPerson), "")).getMessage();
        assertEquals("Имя файла пустое",message);
    }

    @Test
    @DisplayName("Должен корректно записать объект Person в CSV")
    void shouldWritePersonToCsv() throws IOException {
        String filePath = testDir.resolve("person_test").toString();

        csvWritable.writeToFile(List.of(validPerson),filePath);

        File file = new File(filePath + ".csv");
        assertTrue(file.exists());

        List<String> lines = Files.readAllLines(file.toPath());
        assertTrue(lines.size() == 2);

        String firstPersonLine = lines.get(1);

        assertTrue(firstPersonLine.contains(validPerson.getFirstName()));
        assertTrue(firstPersonLine.contains(validPerson.getLastName()));
        assertTrue(firstPersonLine.contains(String.valueOf(validPerson.getDayOfBirth())));
        assertTrue(firstPersonLine.contains(validPerson.getMonthOfBirth().name()));
        assertTrue(firstPersonLine.contains(String.valueOf(validPerson.getYearOfBirth())));
    }

    @Test
    @DisplayName("Должен игнорировать поля с аннотацией @Ignored")
    void shouldIgnoreFieldsWithIgnoredAnnotation() throws IOException {
        List<Example> examples = List.of(
                Example.builder()
                        .field("exampleField")
                        .ignoredField("invisibleField")
                        .build()
        );

        String filePath = testDir.resolve("example_test").toString();

        csvWritable.writeToFile(examples, filePath);

        File file = new File(filePath + ".csv");
        List<String> lines = Files.readAllLines(file.toPath());

        assertTrue(lines.get(0).contains("field"));
        assertFalse(lines.get(0).contains("ignoredField"));

        assertTrue(lines.get(1).contains("exampleField"));
        assertFalse(lines.get(1).contains("invisibleField"));
    }

    @Test
    @DisplayName("Должен перезаписывать существующий файл")
    void shouldOverwriteExistingFile() throws IOException {
        List<Person> firstData = List.of(
                Person.builder().firstName("First").build()
        );

        List<Person> secondData = List.of(
                Person.builder().firstName("Second").build()
        );

        String filePath = testDir.resolve("overwrite_test").toString();

        csvWritable.writeToFile(firstData, filePath);
        csvWritable.writeToFile(secondData, filePath);

        File file = new File(filePath + ".csv");
        List<String> lines = Files.readAllLines(file.toPath());

        assertTrue(lines.get(1).contains("Second"));
        assertFalse(lines.get(1).contains("First"));
    }
}