package org.dspace.app.rest.model;

import java.util.Arrays;

import org.dspace.app.rest.DiscoveryRestController;

/**
 * This class' purpose is to create a container for the information used in the SearchPivotValueResource
 */
public class SearchPivotValueRest extends RestAddressableModel {

    public static final String NAME = "discover";
    public static final String PLURAL_NAME = NAME;
    public static final String CATEGORY = RestModel.DISCOVER;

    private String[] values;
    private long count;

    public void setValues(String[] values) {
        this.values = values;
    }

    public String[] getValues() {
        return values;
    }

    public void addValue(String value) {
        if (values == null) {
            // add value as the first value in the array
            values = new String[]{value};
        } else {
            // add value to the end of the array
            String[] newValues = Arrays.copyOf(values, values.length + 1);
            newValues[newValues.length - 1] = value;
            values = newValues;
        }
    }

    public String getCategory() {
        return CATEGORY;
    }

    public String getType() {
        return NAME;
    }

    /**
     * The plural name is the same as the singular name
     */
    @Override
    public String getTypePlural() {
        return PLURAL_NAME;
    }

    public Class getController() {
        return DiscoveryRestController.class;
    }

    public long getCount() {
        return count;
    }

    public void setCount(final long count) {
        this.count = count;
    }
}
