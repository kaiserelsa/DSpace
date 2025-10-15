/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.model.hateoas;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.dspace.app.rest.model.DiscoveryResultsRest;
import org.dspace.app.rest.model.SearchPivotEntryRest;
import org.dspace.app.rest.model.SearchPivotValueRest;

/**
 * This class' purpose is to create a container for the information, links and embeds for the facet values on various
 * endpoints
 */
public class SearchPivotValueResource extends HALResource<SearchPivotValueRest> {

    @JsonIgnore
    private SearchPivotEntryRest pivotData;

    @JsonIgnore
    private DiscoveryResultsRest searchData;

    public SearchPivotValueResource(final SearchPivotValueRest data, final SearchPivotEntryRest facetData,
                                    final DiscoveryResultsRest searchData) {
        super(data);
        this.pivotData = facetData;
        this.searchData = searchData;
    }

    public SearchPivotEntryRest getPivotData() {
        return pivotData;
    }

    public DiscoveryResultsRest getSearchData() {
        return searchData;
    }

    @JsonIgnore
    public SearchPivotValueRest getValueData() {
        return getContent();
    }
}
