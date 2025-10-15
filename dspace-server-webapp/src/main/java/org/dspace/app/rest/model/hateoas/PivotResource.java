package org.dspace.app.rest.model.hateoas;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;
import org.dspace.app.rest.model.SearchPivotEntryRest;
import org.dspace.app.rest.model.SearchResultsRest;
import org.dspace.app.rest.model.hateoas.annotations.RelNameDSpaceResource;
import org.springframework.data.domain.Pageable;

import java.util.LinkedList;
import java.util.List;

@RelNameDSpaceResource(SearchResultsRest.NAME)
public class PivotResource extends HALResource<SearchResultsRest> {

    @Getter
    @JsonIgnore
    private List<SearchPivotEntryResource> pivotResources = new LinkedList<>();

    public PivotResource(SearchResultsRest searchResultsRest, Pageable page) {

        super(searchResultsRest);

        embedPivotResults(searchResultsRest, page);
    }

    private void embedPivotResults(SearchResultsRest data, Pageable page) {
        int i = 0;
        for (SearchPivotEntryRest searchPivotEntryRest : CollectionUtils.emptyIfNull(data.getPivots())) {
            if (i >= page.getOffset() && i < page.getOffset() + page.getPageSize()) {
                pivotResources.add(new SearchPivotEntryResource(searchPivotEntryRest, data));
            }
        }
        embedResource("pivots", pivotResources);
    }
}
