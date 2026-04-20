package cn.itcast.hotel;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryVariant;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import co.elastic.clients.elasticsearch.core.search.HighlightField;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HitsMetadata;
import co.elastic.clients.util.NamedValue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.naming.directory.SearchResult;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@SpringBootTest
public class HotelSearchTest {
    private ElasticsearchClient esClient;
    @Test
    void SearchAll() throws IOException {
        SortOptions.Builder sortOptionsBuilder = new SortOptions.Builder();
        sortOptionsBuilder.field(v->v.field("price").order(SortOrder.Asc));
        SearchResponse<Map> hotel = esClient.search(s -> s.index("hotel")
                .query(m -> m.matchAll(n -> n))
                        .from(0)
                        .size(5)
                        .sort(sortOptionsBuilder.build())
                , Map.class

        );
        HitsMetadata<Map> hits = hotel.hits();
        List<Hit<Map>> hits1 = hits.hits();
        for(Hit<Map> h:hits1)
        {
            Map<String, Object> source = h.source();
            System.out.println(source);
        }
//        System.out.println(hotel);

    }
        @Test
    void SearchAllHighlight() throws IOException {
        SearchResponse<Map> hotel = esClient.search(s -> s.index("hotel")
                .query(m -> m.match(n->n.query("如家").field("all")))
                        .highlight(h->h.preTags("<em>")
        .postTags("</em>").
                                        fields(NamedValue.of("name",
                            HighlightField.of(hh->hh.requireFieldMatch(false))))
                        )


                , Map.class

        );
        HitsMetadata<Map> hits = hotel.hits();
        List<Hit<Map>> hits1 = hits.hits();
        for(Hit<Map> h:hits1)
        {
            Map<String, List<String>> highlight = h.highlight();
            System.out.println(highlight.get("name").toString());
        }
//        System.out.println(hotel);

    }
    @Test
    void SearchMatch() throws IOException {
        SearchResponse<Map> hotel = esClient.search(s -> s.index("hotel")
                .query(m ->m.match(v->v.field("all")
                                .query("如家")
                        )
                )
                , Map.class

        );
        HitsMetadata<Map> hits = hotel.hits();
        List<Hit<Map>> hits1 = hits.hits();
        for(Hit<Map> h:hits1)
        {
            Map<String, Object> source = h.source();
            System.out.println(source);
        }
//        System.out.println(hotel);

    }
    @Test
    void SearchPrecise() throws IOException {
        SearchResponse<Map> hotel = esClient.search(s -> s.index("hotel")
                .query(m ->
                        m.bool(
                                b->b.must(n->n.term(v->v.field("city").value("上海")))
                                        .filter(f->f.range(v->v.number(
                                                c->c.field("price").lte(250.0))))
                                )




                )

                , Map.class

        );
        HitsMetadata<Map> hits = hotel.hits();
        List<Hit<Map>> hits1 = hits.hits();
        for(Hit<Map> h:hits1)
        {
            Map<String, Object> source = h.source();
            System.out.println(source);
        }
//        System.out.println(hotel);

    }
    @BeforeEach
    void setUp() {
       String serverUrl = "http://localhost:9201";
        esClient= ElasticsearchClient.of(b -> b
            .host(serverUrl)
        );

    }

    @AfterEach
    void tearDown() throws IOException {
        esClient.close();
    }
}
