package cn.itcast.hotel;

import cn.itcast.hotel.pojo.Hotel;
import cn.itcast.hotel.pojo.HotelDoc;
import cn.itcast.hotel.service.IHotelService;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.bulk.BulkResponseItem;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.DeleteIndexRequest;
import co.elastic.clients.elasticsearch.indices.GetIndexRequest;
import co.elastic.clients.elasticsearch.indices.GetIndexResponse;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static co.elastic.clients.elasticsearch._types.query_dsl.Query.Kind.Type;

@SpringBootTest
public class HotelDocTest {
    @Resource
    IHotelService iHotelService;
    private ElasticsearchClient esClient;
    @Test
    void testCreateDoc() throws IOException {
        Hotel byId = iHotelService.getById(36934);
        HotelDoc hotelDoc = new HotelDoc(byId);
        Reader reader = new StringReader(JSON.toJSONString(hotelDoc));
        IndexRequest<JsonData> request = IndexRequest.of(i -> i
                .id(hotelDoc.getId().toString())
            .index("hotel")
            .withJson(reader)
        );
        IndexResponse response = esClient.index(request);

    }
    @Test
    void testGetDoc() throws IOException {
        GetRequest getRequest=new GetRequest.Builder().index("hotel").id("36934").build();
        GetResponse<JsonData> voidGetResponse = esClient.get(getRequest,JsonData.class);
        HotelDoc hotelDoc = JSON.parseObject(voidGetResponse.source().toString(), HotelDoc.class);
        System.out.println(hotelDoc);

    }
    @Test
    void UpdateDoc() throws IOException {
//        Reader reader = new StringReader("{\"address\":\"静安交通路41号\"}");
        Map<String, Object> doc = new HashMap<>();
        doc.put("address","静安交通路41号");
        UpdateRequest updateRequest=new UpdateRequest.Builder<>().id("36934").index("hotel")
//                .withJson(reader)
                .doc(
                doc
                )
                .build();
//
        UpdateResponse update = esClient.update(updateRequest, Map.class);
//         HotelDoc hotelDoc = JSON.parseObject(update.s.toString(), HotelDoc.class);
//        System.out.println(hotelDoc)
        System.out.println(update);

    }
    @Test
    void testBulkDoc() throws IOException {
        List<HotelDoc> list = iHotelService.list().stream().map(HotelDoc::new).toList();

        BulkRequest.Builder br = new BulkRequest.Builder();

        for (HotelDoc product : list) {
            br.operations(op -> op
                .index(idx -> idx
                    .index("hotel")
                    .id(product.getId().toString())
                    .document(product)
                )
            );
        }
      BulkResponse response = esClient.bulk(br.build());

        if (response.errors()) {
            System.err.println("批量操作有错误:");
            for (BulkResponseItem item : response.items()) {
                if (item.error() != null) {
                    System.err.println("  ID: " + item.id() + ", 错误: " +
                        item.error().reason());
                }
            }
        } else {
            System.out.println("批量索引成功: " + response.items().size() + " 条");
        }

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
