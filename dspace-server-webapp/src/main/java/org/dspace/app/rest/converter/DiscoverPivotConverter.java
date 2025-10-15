/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.converter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections4.CollectionUtils;
import org.dspace.app.rest.model.SearchPivotEntryRest;
import org.dspace.app.rest.model.SearchPivotValueRest;
import org.dspace.app.rest.model.SearchResultsRest;
import org.dspace.app.rest.parameter.SearchFilter;
import org.dspace.app.rest.projection.Projection;
import org.dspace.core.Context;
import org.dspace.discovery.DiscoverResult;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class DiscoverPivotConverter {

    public SearchResultsRest convert(Context context, String query, List<String> dsoTypes, String configurationName,
                                     String dsoScope, List<SearchFilter> searchFilters, final Pageable page,
                                     DiscoverResult searchResult,
                                     Projection projection) {

        SearchResultsRest searchResultsRest = new SearchResultsRest();
        searchResultsRest.setProjection(projection);

        setRequestInformation(context, query, dsoTypes, configurationName, dsoScope, searchFilters, page,
                searchResultsRest);
        addPivotValues(searchResult, searchResultsRest, projection);

        return searchResultsRest;
    }

    /**
     * Fill the pivot values information in the SearchResultsRest using the information in the api DiscoverResult object
     *
     * @param searchResult  the api DiscoverResult object
     * @param resultsRest   the SearchResultsRest to fill
     * @param projection    the current projection
     */
    public void addPivotValues(final DiscoverResult searchResult, final SearchResultsRest resultsRest,
                               final Projection projection) {

        for (Map.Entry<String, List<DiscoverResult.FacetPivotResult>> entryPivotResults : searchResult
                .getFacetPivotResults().entrySet()) {
            String pivotField = entryPivotResults.getKey();
            SearchPivotEntryRest pivotEntry = new SearchPivotEntryRest(pivotField);
            pivotEntry.setProjection(projection);
            pivotEntry.setHasMore(false);
            pivotEntry.setFacetLimit(-1);
            List<DiscoverResult.FacetPivotResult> pivotValues = entryPivotResults.getValue();
            List<SearchPivotValueRest> out = new ArrayList<>();
            if (pivotValues != null && !pivotValues.isEmpty()) {
                List<String> path = new ArrayList<>();
                for (DiscoverResult.FacetPivotResult root : pivotValues) {
                    // Recursively collect all paths to leaf nodes in the pivot tree (Depth-First Search)
                    collectPathsToLeafs(root, path, out, projection);
                }
            }
            pivotEntry.setValues(out);
            resultsRest.addPivotEntry(pivotEntry);
        }
    }

    private void collectPathsToLeafs(DiscoverResult.FacetPivotResult node, List<String> path,
                                     List<SearchPivotValueRest> out, final Projection projection) {
        if (node == null) {
            return;
        }

        // Add current node value to path (can be null)
        path.add(node.getValue());

        DiscoverResult.FacetPivotResult[] children = node.getPivot();
        boolean isLeaf = (children == null || children.length == 0);

        if (isLeaf) {
            // Leaf: generate SearchPivotValueRest with current path and count
            SearchPivotValueRest row = new SearchPivotValueRest();
            row.setProjection(projection);
            // Copy path -> values array
            row.setValues(path.toArray(new String[0]));
            // count of the leaf node
            row.setCount(node.getCount());
            out.add(row);
        } else {
            // Not leaf: recursively process all children
            for (DiscoverResult.FacetPivotResult child : children) {
                collectPathsToLeafs(child, path, out, projection);
            }
        }

        // remove current value from path (leaving stack frame)
        path.remove(path.size() - 1);
    }

    private void setRequestInformation(final Context context, final String query, final List<String> dsoTypes,
                                       final String configurationName, final String scope,
                                       final List<SearchFilter> searchFilters, final Pageable page,
                                       final SearchResultsRest resultsRest) {
        resultsRest.setQuery(query);
        resultsRest.setConfiguration(configurationName);
        resultsRest.setDsoTypes(dsoTypes);
        resultsRest.setSort(SearchResultsRest.Sorting.fromPage(page));

        resultsRest.setScope(scope);

        SearchFilterToAppliedFilterConverter searchFilterToAppliedFilterConverter = new
                SearchFilterToAppliedFilterConverter();
        for (SearchFilter searchFilter : CollectionUtils.emptyIfNull(searchFilters)) {
            resultsRest
                    .addAppliedFilter(searchFilterToAppliedFilterConverter.convertSearchFilter(context, searchFilter));
        }
    }
}
