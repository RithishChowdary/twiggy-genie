package com.twiggy.genie.genie;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.Test;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RemoteMcpToolCallbackTest {

    @Test
    void providerCreatesCallbacksForAllEightRemoteTools() {
        List<String> names = List.of("search_restaurants", "get_menu", "add_to_cart", "view_cart",
                "preview_order", "place_order", "track_order", "cancel_order");
        List<McpSchema.Tool> tools = names.stream()
                .map(name -> McpSchema.Tool.builder(name, Map.of("type", "object")).description(name).build())
                .toList();
        McpSyncClient client = mock(McpSyncClient.class);
        when(client.isInitialized()).thenReturn(true);
        when(client.getClientCapabilities()).thenReturn(McpSchema.ClientCapabilities.builder().build());
        when(client.getClientInfo()).thenReturn(new McpSchema.Implementation("test", "1"));
        when(client.listTools()).thenReturn(new McpSchema.ListToolsResult(tools, null));

        SyncMcpToolCallbackProvider provider = new SyncMcpToolCallbackProvider(List.of(client));
        ToolCallback[] callbacks = provider.getToolCallbacks();

        assertEquals(names.size(), callbacks.length);
        assertEquals(names.stream().sorted().toList(),
                java.util.Arrays.stream(callbacks)
                        .map(callback -> callback.getToolDefinition().name())
                        .sorted().toList());
    }
}
