package io.munkush.app.enums;



import java.util.Arrays;
import java.util.List;

/**
 * @param uz   Узбекский
 * @param ru   Русский
 * @param code Код для callbackData
 */
public record Region(String code, String uz, String ru) {

    public static final List<Region> ALL = Arrays.asList(
            new Region("REG_ALM", "Алмазарский район", "Алмазарский район"),
            new Region("REG_BEK", "Бектемирский район", "Бектемирский район"),
            new Region("REG_MU", "Мирзо-Улугбекский район", "Мирзо-Улугбекский район"),
            new Region("REG_SER", "Сергелийский район", "Сергелийский район"),
            new Region("REG_UCH", "Учтепинский район", "Учтепинский район"),
            new Region("REG_CHI", "Чиланзарский район", "Чиланзарский район"),
            new Region("REG_YAK", "Яккасарайский район", "Яккасарайский район"),
            new Region("REG_YUN", "Юнусабадский район", "Юнусабадский район")
    );

}
