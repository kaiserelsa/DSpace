package org.dspace.app.rest.model.hateoas;

import java.util.LinkedList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;
import org.dspace.app.rest.model.SearchFacetEntryRest;
import org.dspace.app.rest.model.SearchPivotEntryRest;
import org.dspace.app.rest.model.SearchResultsRest;
import org.dspace.app.rest.model.hateoas.annotations.RelNameDSpaceResource;

@RelNameDSpaceResource(SearchResultsRest.NAME)
public class PivotResource extends HALResource<SearchResultsRest> {

    @Getter
    @JsonIgnore
    private List<SearchPivotEntryResource> pivotResources = new LinkedList<>();

    @Getter
    @JsonIgnore
    private List<SearchFacetEntryResource> facetResources = new LinkedList<>();

    public PivotResource(SearchResultsRest searchResultsRest) {

        super(searchResultsRest);

        embedPivotResults(searchResultsRest);
        embedFacetResults(searchResultsRest);
    }

    private void embedFacetResults(SearchResultsRest data) {
        for (SearchFacetEntryRest searchFacetEntryRest : CollectionUtils.emptyIfNull(data.getFacets())) {
            facetResources.add(new SearchFacetEntryResource(searchFacetEntryRest, data));
        }
        embedResource("facets", facetResources);
    }

    private void embedPivotResults(SearchResultsRest data) {
        for (SearchPivotEntryRest searchPivotEntryRest : CollectionUtils.emptyIfNull(data.getPivots())) {
                pivotResources.add(new SearchPivotEntryResource(searchPivotEntryRest, data));
        }
        embedResource("pivots", pivotResources);
    }
}
