package cn.itcast.hotel.web;

import cn.itcast.hotel.pojo.PageResult;
import cn.itcast.hotel.pojo.RequestParams;
import cn.itcast.hotel.service.IHotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("hotel")
public class HotelController {

    @Autowired
    private IHotelService hotelService;

    @PostMapping("/list")
    public PageResult search(@RequestBody RequestParams params) {
        return hotelService.search(params);
    }
    @PostMapping("/filters")
    public Map<String, List<String>>filter(@RequestBody RequestParams params) throws IOException {
        return hotelService.filters(params);
    }
    @GetMapping("/suggestion")
    public List<String> suggestion(String key) throws IOException {
        return hotelService.suggestion(key);
    }
}
