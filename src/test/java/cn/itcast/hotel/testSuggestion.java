package cn.itcast.hotel;

import cn.itcast.hotel.service.IHotelService;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.CompletionSuggestOption;
import co.elastic.clients.elasticsearch.core.search.Suggestion;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@SpringBootTest
public class testSuggestion {
     private ElasticsearchClient esClient;

    @Test
    void testSuggest() throws IOException {
        SearchResponse<Void> search = esClient.search(s -> s.suggest(v -> v.suggesters("suggts"
                , st -> st.prefix("s")
                        .completion(m -> m.size(10).field("suggestion").skipDuplicates(true))
        )));
        Map<String, List<Suggestion<Void>>> suggest = search.suggest();
        List<Suggestion<Void>> suggts = suggest.get("suggts");
        Suggestion<Void> voidSuggestion = suggts.get(0);
        List<CompletionSuggestOption<Void>> options = voidSuggestion.completion().options();
        options.forEach(o->System.out.println(o.text()));

    }


    @BeforeEach
    void setUp() throws IOException {
       String serverUrl = "http://localhost:9201";
        esClient= ElasticsearchClient.of(b -> b
            .host(serverUrl)
                .jsonMapper(new JacksonJsonpMapper())
        );

    }

    @AfterEach
    void tearDown() throws IOException {
        esClient.close();
    }
}
