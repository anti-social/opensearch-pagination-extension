package dev.evo.opensearch;

import dev.evo.opensearch.plugin.PaginationPlugin;
import org.opensearch.common.settings.Settings;
import org.opensearch.index.query.QueryBuilders;
import org.opensearch.index.query.functionscore.ScoreFunctionBuilders;
import org.opensearch.plugins.Plugin;
import org.opensearch.script.Script;
import org.opensearch.search.builder.SearchSourceBuilder;
import org.opensearch.test.OpenSearchIntegTestCase;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

import static org.opensearch.cluster.metadata.IndexMetadata.SETTING_NUMBER_OF_SHARDS;
import static org.opensearch.common.xcontent.XContentFactory.jsonBuilder;
import static org.opensearch.test.hamcrest.OpenSearchAssertions.assertAcked;
import static org.opensearch.test.hamcrest.OpenSearchAssertions.assertHitCount;
import static org.opensearch.test.hamcrest.OpenSearchAssertions.assertOrderedSearchHits;

@OpenSearchIntegTestCase.ClusterScope(scope = OpenSearchIntegTestCase.Scope.SUITE)
public class PaginationExtFilterIT extends OpenSearchIntegTestCase {
    private final static int NUMBER_OF_SHARDS = 2;

    @Override
    protected Collection<Class<? extends Plugin>> nodePlugins() {
        return List.of(
            PaginationPlugin.class
        );
    }

    public void testEmpty() throws IOException {
        createIndex(NUMBER_OF_SHARDS);

        var resp = client().prepareSearch()
            .setSource(
                SearchSourceBuilder.searchSource()
                    .query(QueryBuilders.matchAllQuery())
                    .ext(List.of(
                        new PaginationExtBuilder()
                    ))
            )
            .get();
        assertHitCount(resp, 0);
    }

    public void testPaginationDefaults() throws IOException {
        createIndex(NUMBER_OF_SHARDS);
        populateIndex();

        var resp = client().prepareSearch()
            .setSource(
                SearchSourceBuilder.searchSource()
                    .query(
                        QueryBuilders.functionScoreQuery(
                            ScoreFunctionBuilders.fieldValueFactorFunction("rank")
                        )
                    )
                    .ext(List.of(new PaginationExtBuilder()))
            )
            .get();
        assertHitCount(resp, 6);
        assertOrderedSearchHits(resp, "1", "2", "3", "4", "5", "6");
    }

    public void testPagination() throws IOException {
        createIndex(NUMBER_OF_SHARDS);
        populateIndex();

        var resp = client().prepareSearch()
            .setSource(
                SearchSourceBuilder.searchSource()
                    .query(
                        QueryBuilders.functionScoreQuery(
                            ScoreFunctionBuilders.fieldValueFactorFunction("rank")
                        )
                    )
                    .from(2)
                    .size(3)
                    .ext(List.of(new PaginationExtBuilder()))
            )
            .get();
        assertHitCount(resp, 6);
        assertOrderedSearchHits(resp, "3", "4", "5");

        resp = client().prepareSearch()
            .setSource(
                SearchSourceBuilder.searchSource()
                    .query(
                        QueryBuilders.functionScoreQuery(
                            ScoreFunctionBuilders.fieldValueFactorFunction("rank")
                        )
                    )
                    .from(3)
                    .size(5)
                    .ext(List.of(new PaginationExtBuilder()))
            )
            .get();
        assertHitCount(resp, 6);
        assertOrderedSearchHits(resp, "4", "5", "6");
    }

    public void testPaginationOverflow() throws IOException {
        createIndex(NUMBER_OF_SHARDS);
        populateIndex();

        var resp = client().prepareSearch()
            .setSource(
                SearchSourceBuilder.searchSource()
                    .query(
                        QueryBuilders.functionScoreQuery(
                            ScoreFunctionBuilders.fieldValueFactorFunction("rank")
                        )
                    )
                    .from(7)
                    .size(4)
                    .ext(List.of(new PaginationExtBuilder()))
                )
                .get();
        assertHitCount(resp, 6);
        assertOrderedSearchHits(resp);
    }

    private void createIndex(int numShards) throws IOException {
        assertAcked(
            prepareCreate("test")
                .setSettings(Settings.builder().put(SETTING_NUMBER_OF_SHARDS, numShards))
                .setMapping(
                    jsonBuilder()
                        .startObject()
                          .startObject("properties")
                            .startObject("rank")
                              .field("type", "float")
                            .endObject()
                          .endObject()
                        .endObject())
        );
        ensureYellow();
    }

    private void populateIndex() throws IOException {
        client().prepareIndex("test")
            .setId("1")
            .setSource(
                "rank", 2.1
            )
            .get();
        client().prepareIndex("test")
            .setId("2")
            .setSource(
                "rank", 1.9
            )
            .get();
        client().prepareIndex("test")
            .setId("3")
            .setSource(
                "rank", 1.6
            )
            .get();
        client().prepareIndex("test")
            .setId("4")
            .setSource(
                "rank", 1.0
            )
            .get();
        client().prepareIndex("test")
            .setId("5")
            .setSource(
                "rank", 0.8
            )
            .get();
        client().prepareIndex("test")
            .setId("6")
            .setSource(
                "rank", 0.6
            )
            .get();

        refresh();
        ensureYellow();
    }
}
