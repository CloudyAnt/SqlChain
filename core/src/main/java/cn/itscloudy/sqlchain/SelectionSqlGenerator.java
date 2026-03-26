package cn.itscloudy.sqlchain;

/**
 * 查询 sql 生成器 <p>
 */
public class SelectionSqlGenerator {
    private SelectionSqlGenerator() {
    }

    protected static String selections(DataField[] selectableFields) {
        StringBuilder builder = new StringBuilder();
        boolean firstSet = false;
        for (DataField field : selectableFields) {
            if (firstSet) {
                builder.append(',');
            } else {
                firstSet = true;
            }

            builder.append(field.getSelection());
        }
        return builder.toString();
    }
}
