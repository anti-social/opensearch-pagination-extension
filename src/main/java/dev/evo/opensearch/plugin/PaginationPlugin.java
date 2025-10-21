package dev.evo.opensearch.plugin;

import dev.evo.opensearch.PaginationExtBuilder;
import dev.evo.opensearch.PaginationFilter;
import org.opensearch.action.support.ActionFilter;
import org.opensearch.common.settings.Settings;
import org.opensearch.plugins.ActionPlugin;
import org.opensearch.plugins.Plugin;
import org.opensearch.plugins.ScriptPlugin;
import org.opensearch.plugins.SearchPlugin;

import java.util.Collections;
import java.util.List;

public class PaginationPlugin extends Plugin
    implements ActionPlugin, SearchPlugin, ScriptPlugin
{
    private final Settings settings;

    public PaginationPlugin(Settings settings) {
        this.settings = settings;
    }

    @Override
    public List<ActionFilter> getActionFilters() {
        return Collections.singletonList(
            new PaginationFilter(settings)
        );
    }

    @Override
    public List<SearchExtSpec<?>> getSearchExts() {
        return Collections.singletonList(
            new SearchExtSpec<>(
                PaginationExtBuilder.NAME,
                PaginationExtBuilder::new,
                PaginationExtBuilder::fromXContent
            )
        );
    }
}
