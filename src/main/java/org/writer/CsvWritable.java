package org.writer;

import lombok.AllArgsConstructor;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Реализация интерфейса Writable для сохранения объектов в формате CSV.
 * Использует Reflection для автоматического извлечения полей объектов.
 * Поля, помеченные аннотацией @Ignored, не будут включены в CSV.
 */
public class CsvWritable implements Writable{

    /**
     * Разделитель колонок
     */
    private final char FIELD_SEPARATOR;

    /**
     * Разделитель коллекций и массивов
     */
    private final String COLLECTION_SEPARATOR;

    public CsvWritable(char FIELD_SEPARATOR, String COLLECTION_SEPARATOR) {
        this.FIELD_SEPARATOR = FIELD_SEPARATOR;
        this.COLLECTION_SEPARATOR = COLLECTION_SEPARATOR;
    }

    /**
     * Конструктор без параметров для установления стандартных разделителей
     */
    public CsvWritable() {
        this(',', "|");
    }

    /**
     * Сохраняет список объектов в CSV файл.
     *
     * @param data список объектов для сохранения
     * @param fileName имя файла (без расширения .csv)
     * @throws IllegalArgumentException если данные пусты или некорректны
     * @throws RuntimeException если возникает ошибка ввода-вывода
     */
    @Override
    public void writeToFile(List<?> data, String fileName) {
        validateData(data, fileName);

        File file = new File(fileName + ".csv");

        try {
            createDirectories(file);

            try (FileWriter fileWriter = new FileWriter(file)) {
                List<Field> fields = getExportableFields(data.get(0).getClass());

                writeHeaders(fileWriter, fields);

                writeData(fileWriter, data, fields);
            }
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при записи в файл: " + file.getName(),e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Ошибка доступа к полям объекта", e);
        }
    }

    /**
     * Валидирует входные параметры.
     */
    private void validateData(List<?> data, String fileName){
        if (data == null){
            throw new IllegalArgumentException("Отсутствует список данных");
        }
        if (data.isEmpty()){
            throw new IllegalArgumentException("Список данных пуст");
        }
        if (fileName == null){
            throw new IllegalArgumentException("Отсутствует имя файла");
        }
        if (fileName.equals("")){
            throw new IllegalArgumentException("Имя файла пустое");
        }
    }

    /**
     * Создает файл, при его отсутствии, и директории для файла, при необходимости.
     */
    private void createDirectories(File file) throws IOException {
        File parentDir = file.getParentFile();

        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
        if (!file.exists()) {
            file.createNewFile();
        }
    }

    /**
     * Получает список полей класса для экспорта (исключая поля с @Ignored).
     */
    private List<Field> getExportableFields(Class<?> clazz) {
        return Arrays.stream(clazz.getDeclaredFields())
                .filter(field -> !field.isAnnotationPresent(Ignored.class))
                .toList();
    }

    /**
     * Записывает заголовки CSV.
     */
    private void writeHeaders(FileWriter fileWriter, List<Field> fields) throws IOException {
        for (int i = 0; i < fields.size(); i++) {
            fileWriter.write(fields.get(i).getName());
            if (i < fields.size() - 1) {
                fileWriter.write(FIELD_SEPARATOR);
            }
        }
        fileWriter.write("\n");
    }

    /**
     * Записывает данные объектов в CSV.
     */
    private void writeData(FileWriter writer, List<?> data, List<Field> fields) throws IOException, IllegalAccessException {
        for (int i = 0; i < data.size(); i++) {
            Object object = data.get(i);

            for (int fieldIndex = 0; fieldIndex < fields.size(); fieldIndex++) {
                Field field = fields.get(fieldIndex);
                field.setAccessible(true);

                Object value = field.get(object);
                String stringValue = formatValue(value);

                writer.write(stringValue);

                if (fieldIndex < fields.size() - 1) {
                    writer.write(FIELD_SEPARATOR);
                }
            }

            writer.write("\n");
        }
    }

    /**
     * Форматирует значение для CSV.
     * Обрабатывает специальные символы и коллекции.
     */
    private String formatValue(Object value) {
        if (value == null) {
            return "";
        }

        if (value instanceof Collection) {
            return formatCollection((Collection<?>) value);
        }

        if (value.getClass().isArray()) {
            return formatArray(value);
        }

        // Экранирование строк
        return toCsv(value.toString());
    }

    /**
     * Форматирует коллекцию для CSV.
     */
    private String formatCollection(Collection<?> collection) {
        if (collection.isEmpty()) {
            return "";
        }

        StringBuilder stringBuilder = new StringBuilder();
        for (Object object : collection) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(COLLECTION_SEPARATOR);
            }
            stringBuilder.append(object != null ? toCsv(object.toString()) : "");
        }

        return toCsv(stringBuilder.toString());
    }

    /**
     * Форматирует массив для CSV.
     */
    private String formatArray(Object array) {
        if (array instanceof Object[] objectArray) {
            return formatCollection(Arrays.asList(objectArray));
        }

        // Примитивные массивы
        if (array instanceof int[] intArray) {
            StringBuilder sb = new StringBuilder();
            for (int value : intArray) {
                if (sb.length() > 0) sb.append(COLLECTION_SEPARATOR);
                sb.append(value);
            }
            return sb.toString();
        }

        return array.toString();
    }

    /**
     * Редактирует строку для CSV формата (если значение содержит запятые, кавычки или переносы строк).
     */
    private String toCsv(String value) {
        if (value == null) return "";

        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            value = value.replace("\"", "\"\"");
            value = "\"" + value + "\"";
        }

        return value;
    }
}
