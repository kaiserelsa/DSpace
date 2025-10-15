/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.model.hateoas;

import java.util.LinkedList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.apache.commons.collections4.CollectionUtils;
import org.dspace.app.rest.model.DiscoveryResultsRest;
import org.dspace.app.rest.model.SearchPivotEntryRest;
import org.dspace.app.rest.model.SearchPivotValueRest;

/**
 * This class' purpose is to create a container with the information, links and embeds for the different facets on
 * various endpoints
 */
public class SearchPivotEntryResource extends HALResource<SearchPivotEntryRest> {
    @JsonIgnore
    private DiscoveryResultsRest searchData;

    public SearchPivotEntryResource(final SearchPivotEntryRest pivotData, final DiscoveryResultsRest searchData) {
        super(pivotData);
        this.searchData = searchData;

        addEmbeds();
    }

    public SearchPivotEntryResource(final SearchPivotEntryRest pivotData) {
        this(pivotData, null);
    }

    @JsonIgnore
    public SearchPivotEntryRest getFacetData() {
        return getContent();
    }

    public DiscoveryResultsRest getSearchData() {
        return searchData;
    }

    private void addEmbeds() {
        if (searchData != null) {
            List<SearchPivotValueResource> valueResourceList = new LinkedList<>();

            for (SearchPivotValueRest valueRest : CollectionUtils.emptyIfNull(getContent().getValues())) {
                SearchPivotValueResource valueResource = new SearchPivotValueResource(valueRest, getContent(),
                        searchData);
                valueResourceList.add(valueResource);
            }

            embedResource("values", valueResourceList);
        }
    }
}
