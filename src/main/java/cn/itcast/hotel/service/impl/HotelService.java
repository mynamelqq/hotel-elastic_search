package cn.itcast.hotel.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.MapToBeanCopier;
import cn.itcast.hotel.mapper.HotelMapper;
import cn.itcast.hotel.pojo.Hotel;
import cn.itcast.hotel.pojo.HotelDoc;
import cn.itcast.hotel.pojo.PageResult;
import cn.itcast.hotel.pojo.RequestParams;
import cn.itcast.hotel.service.IHotelService;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.*;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.CompletionSuggestOption;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HitsMetadata;
import co.elastic.clients.elasticsearch.core.search.Suggestion;
import co.elastic.clients.elasticsearch.sql.QueryRequest;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.util.ObjectBuilder;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HotelService extends ServiceImpl<HotelMapper, Hotel> implements IHotelService {
    @Autowired
    private ElasticsearchClient esClient;
    @Override
    public PageResult search(RequestParams params) {
        String key = params.getKey();
        Integer page = params.getPage();
        Integer size = params.getSize();
        String sortBy = params.getSortBy();
        String brand = params.getBrand();
        String city = params.getCity();
        String starName = params.getStarName();
        Integer minPrice = params.getMinPrice();
        Integer maxPrice = params.getMaxPrice();
        String location = params.getLocation();
        BoolQuery.Builder boolQuery=new BoolQuery.Builder();
        Query.Builder query = new Query.Builder();
        if(StringUtils.isBlank(key)){
            query.matchAll(m->m);
        }
        else query.match(n -> n.field("all").query(key));
        boolean ok=false;
        SearchResponse<Map> hotel = null;
        if(StringUtils.isNotBlank(city))
        {
            ok=true;
            boolQuery.filter(m->m.term(v->v.value(city).field("city")));
        }
        if(StringUtils.isNotBlank(brand))
        {
            ok=true;
            boolQuery.filter(f->f.term(v->v.value(brand).field("brand")));
        }
        if(StringUtils.isNotBlank(starName)){ok=true;
            boolQuery.filter(f->f.term(v->v.value(starName).field("starName")));
        }
        if(ObjectUtils.isNotEmpty(minPrice)&&ObjectUtils.isNotEmpty(maxPrice)){
            ok=true;
            boolQuery.filter(f->f.range(v->v.number(n->n.field("price").lte(maxPrice.doubleValue()).gte(minPrice.doubleValue()))));
        }
        boolean loc=false;
        SortOptions.Builder sortBuilder=new SortOptions.Builder();
        if(StringUtils.isNotBlank(location))
        {

            String[] split = location.split(",");
            double lat=Double.parseDouble(split[0]);
            double lng=Double.parseDouble(split[1]);
            loc=true;
            sortBuilder.geoDistance(v->v.field("location").order(SortOrder.Asc).unit(DistanceUnit.Kilometers)
                    .location(GeoLocation.of(f->f.latlon(s->s.lat(lat).lon(lng)))));
        }
        BoolQuery build = boolQuery.build();
//        FunctionScore.Builder builder = new FunctionScore.Builder();
//        FunctionScore isAD = builder.filter(v -> v.term(t -> t.field("isAD").value(true)))
//                .weight(1.0).build();

        if(ok)query.bool(build);
//        query.functionScore(v->v.functions(isAD));
        Query build1 = query.build();
        SearchRequest.Builder search=new SearchRequest.Builder();
        try {
            SearchRequest.Builder hotel1 = search.index("hotel")
                    .query(build1)

                    .from((page - 1) * size).size(size);
            if(loc){
                hotel1.sort(sortBuilder.build());
            }
            hotel=esClient.search(hotel1.build(),Map.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        PageResult pageResult=new PageResult();


        HitsMetadata<Map> hits = hotel.hits();
        List<Hit<Map>> hits1 = hits.hits();
        pageResult.setTotal(hits.total().value());
        List<HotelDoc>ls=new ArrayList<>();

        for(Hit<Map> h:hits1)
        {
            Map<String, Object> source = h.source();
            List<FieldValue> sort = h.sort();
            if(sort.size()>0)
            {
                source.put("distance",sort.get(0).doubleValue());
            }
            HotelDoc hotelDoc = BeanUtil.fillBeanWithMap(source, new HotelDoc(), true);
            ls.add(hotelDoc);
        }
        pageResult.setHotels(ls);
        return pageResult;
    }

    @Override
    public Map<String, List<String>> filters(RequestParams params) throws IOException {
        SearchRequest.Builder s=new SearchRequest.Builder();
        String key = params.getKey();
        String brand = params.getBrand();
        String city = params.getCity();
        String starName = params.getStarName();
        Integer minPrice = params.getMinPrice();
        Integer maxPrice = params.getMaxPrice();
        BoolQuery.Builder boolQuery=new BoolQuery.Builder();
         Query.Builder qeury=new Query.Builder();
        if(StringUtils.isBlank(key)){
            qeury.matchAll(m->m);
        }
        else qeury.match(n -> n.field("all").query(key));
        boolean ok=false;
        if(StringUtils.isNotBlank(city))
        {
            ok=true;
            boolQuery.filter(m->m.term(v->v.value(city).field("city")));
        }
        if(StringUtils.isNotBlank(brand))
        {
            ok=true;
            boolQuery.filter(f->f.term(v->v.value(brand).field("brand")));
        }
        if(StringUtils.isNotBlank(starName)){ok=true;
            boolQuery.filter(f->f.term(v->v.value(starName).field("starName")));
        }
        if(ObjectUtils.isNotEmpty(minPrice)&&ObjectUtils.isNotEmpty(maxPrice)){
            ok=true;
            boolQuery.filter(f->f.range(v->v.number(n->n.field("price").lte(maxPrice.doubleValue()).gte(minPrice.doubleValue()))));
        }
        if(ok)qeury.bool(boolQuery.build());

        s.size(0).             query(qeury.build()).
        aggregations("aggres",v->v.terms(t->t.field("brand").size(20)))
                .aggregations("aggrec",v->v.terms(t->t.field("city").size(10))).
                aggregations("aggress",v->v.terms(b-> b.field("starName").size(10)))


                .index("hotel");
        Map<String,List<String>> map=new HashMap<>();
        SearchResponse<Void> search = esClient.search(s.build());
        System.out.println(search.toString());
        Map<String, Aggregate> aggregations = search.aggregations();
        Aggregate aggres = aggregations.get("aggres");
        Aggregate aggrec = aggregations.get("aggrec");
        Aggregate aggress = aggregations.get("aggress");
        StringTermsAggregate sterms1 = aggres.sterms();
        StringTermsAggregate sterms2= aggrec.sterms();
        StringTermsAggregate sterms3 = aggress.sterms();
        List<String>l1=new ArrayList<>();
        List<String>l2=new ArrayList<>();
        List<String>l3=new ArrayList<>();
        sterms1.buckets().array().forEach(bucket->{
            l1.add(bucket.key().stringValue());
        });
       sterms2.buckets().array().forEach(bucket->{
            l2.add(bucket.key().stringValue());
        });
        sterms3.buckets().array().forEach(bucket->{
            l3.add(bucket.key().stringValue());
        });
        map.put("brand",l1);
        map.put("city",l2);
        map.put("starName",l3);

        return map;
    }

    @Override
    public List<String> suggestion(String keyword) throws IOException {
        SearchResponse<Void> search = esClient.search(s -> s.suggest(v -> v.suggesters("suggts"
                , st -> st.prefix(keyword)
                        .completion(m -> m.size(10).field("suggestion").skipDuplicates(true))
        )));
        Map<String, List<Suggestion<Void>>> suggest = search.suggest();
        List<Suggestion<Void>> suggts = suggest.get("suggts");
        Suggestion<Void> voidSuggestion = suggts.get(0);
        List<CompletionSuggestOption<Void>> options = voidSuggestion.completion().options();
        return options.stream().map(CompletionSuggestOption::text).toList();

    }

    @Override
    public void put(Long id) throws IOException {
        Hotel byId = this.getById(id);
        HotelDoc hotelDoc = new HotelDoc(byId);
        Reader reader = new StringReader(JSON.toJSONString(hotelDoc));
        IndexRequest<JsonData> request = IndexRequest.of(i -> i
                .id(hotelDoc.getId().toString())
            .index("hotel")
            .withJson(reader)
        );
        IndexResponse response = esClient.index(request);
    }

    @Override
    public void delete(Long id) throws IOException {
         esClient.delete(d->d.index("hotel").id(id.toString()));
    }
}
