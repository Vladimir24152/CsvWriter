package org.writer;

import org.writer.model.Example;
import org.writer.model.Person;
import org.writer.model.Student;

import java.util.List;

import static org.writer.model.Months.JANUARY;

public class Main {
    public static void main(String[] args) {

        List<Person> people = List.of(
                Person.builder()
                        .firstName("PersonName1")
                        .lastName("PersonLastName1")
                        .dayOfBirth(1)
                        .monthOfBirth(JANUARY)
                        .yearOfBirth(2001)
                        .build(),
                Person.builder()
                        .firstName("PersonName2")
                        .lastName("PersonLastName2")
                        .dayOfBirth(2)
                        .monthOfBirth(JANUARY)
                        .yearOfBirth(2002)
                        .build()
        );

        CsvWritable csvWritable = new CsvWritable();
        csvWritable.writeToFile(people,"people");

        List<Student> students = List.of(
              Student.builder()
                      .name("StudentName1")
                      .score(List.of("String1","String2"))
                      .build()
        );

        csvWritable.writeToFile(students,"students");

        List<Example> examples = List.of(
                Example.builder()
                        .field("example1")
                        .ignoredField("Ignored")
                        .build(),
                Example.builder()
                        .field("example2")
                        .ignoredField("Ignored2")
                        .build()
        );

        csvWritable.writeToFile(examples,"examples");
    }
}