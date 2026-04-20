package cn.itcast.hotel;

import cn.itcast.hotel.pojo.Hotel;
import cn.itcast.hotel.pojo.HotelDoc;
import cn.itcast.hotel.service.IHotelService;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.BucketMetricValueAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.bulk.BulkResponseItem;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@SpringBootTest
public class HotelTestAggregation {
    private ElasticsearchClient esClient;
    @Autowired
    private IHotelService iHotelService;
    @Test
    void testAggregation() throws IOException {
        SearchRequest.Builder s=new SearchRequest.Builder();
        s.size(0).
        aggregations("aggres",v->v.terms(t->t.field("brand").size(20))).index("hotel");
        SearchResponse<Void> search = esClient.search(s.build());
        System.out.println(search.toString());
        Map<String, Aggregate> aggregations = search.aggregations();
        Aggregate aggres = aggregations.get("aggres");
        StringTermsAggregate sterms = aggres.sterms();
        sterms.buckets().array().forEach(bucket->{
            System.out.println("  " + bucket.key().stringValue() + ": " + bucket.docCount());
        });
    }
    @Test
    void contextLoads() throws IOException {
//        Map<String, List<String>> filters = iHotelService.filters();
//        System.out.println(filters);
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
