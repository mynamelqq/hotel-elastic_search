package cn.itcast.hotel;


import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.DeleteIndexRequest;
import co.elastic.clients.elasticsearch.indices.GetIndexRequest;
import co.elastic.clients.elasticsearch.indices.GetIndexResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.io.InputStream;

import static cn.itcast.hotel.constants.HotelIndexConstants.MAPPING_TEMPLATE;

@SpringBootTest
class HotelIndexTest {

    private ElasticsearchClient esClient;

    @Test
    void testCreateIndex() throws IOException {
        // 1.准备Request      PUT /hotel
        InputStream inputStream=this.getClass().getResourceAsStream("/creat_index.json");

        CreateIndexRequest hotel = CreateIndexRequest.of(c -> c
                .index("hotel").withJson(inputStream)
        );

        boolean acknowledged = esClient.indices().create(hotel).acknowledged();

    }

    @Test
    void testExistsIndex() throws IOException {
        GetIndexRequest getIndexRequest=new GetIndexRequest.Builder().index("hotel").build();
        GetIndexResponse getIndexResponse = esClient.indices().get(getIndexRequest);
        System.out.println(getIndexResponse.toString());
    }
    @Test
    void testDeleteIndex() throws IOException {
//        // 1.准备Request
//        DeleteIndexRequest request = new DeleteIndexRequest("hotel");
//        // 3.发送请求
//        client.indices().delete(request, RequestOptions.DEFAULT);
        DeleteIndexRequest deleteIndexRequest=new DeleteIndexRequest.Builder().index("hotel").build();
        boolean acknowledged = esClient.indices().delete(deleteIndexRequest).acknowledged();
    }


    @BeforeEach
    void setUp() throws IOException {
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
