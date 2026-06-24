package com.shopmall.service.impl;

import com.shopmall.dao.ProductDao;
import com.shopmall.service.ProductService;
import com.shopmall.vo.ProductVO;
import com.shopmall.vo.ProductOptionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductServiceImpl implements ProductService {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(ProductServiceImpl.class);

    @Autowired
    private ProductDao productDao;

    public List<ProductVO> getOnSaleProducts() {
        return productDao.findAllOnSale();
    }

    public List<ProductVO> searchProducts(Map<String, Object> cond) {
        return productDao.search(cond);
    }

    public Map<String, Object> getProductDetail(long productId) {
        Map<String, Object> result = new HashMap<String, Object>();
        ProductVO product = productDao.findById(productId);
        List<ProductOptionVO> options = productDao.findOptionsByProductId(productId);
        result.put("product", product);
        result.put("options", options);
        result.put("priceLabel", java.text.NumberFormat.getInstance().format(product.getPrice()) + " KRW");
        StringBuilder dd = new StringBuilder();
        for (com.shopmall.vo.ProductOptionVO o : options) {
            dd.append("<option value='").append(o.getOptionId()).append("'>")
              .append(o.getOptionName()).append(" (+").append(o.getExtraPrice()).append(")</option>");
        }
        result.put("optionDropdownHtml", dd.toString());
        result.put("badgeHtml", "SOLD_OUT".equals(product.getStatus()) ? "<span class='badge'>SOLD OUT</span>" : "");
        return result;
    }

    public ProductVO getProduct(long id) {
        return productDao.findById(id);
    }

    public List<Map<String, Object>> getCategorySummary() {
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("minCount", Integer.valueOf(1));
        return productDao.findCategorySummary(p);
    }

    public List<Map<String, Object>> getTopSellers(int n) {
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("limit", Integer.valueOf(n));
        return productDao.findTopSellers(p);
    }

    public List<Map<String, Object>> getLowStock(int threshold) {
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("threshold", Integer.valueOf(threshold));
        return productDao.findLowStockOptions(p);
    }

    public List<ProductVO> getProductsPaged(int page, int size) {
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("limit", Integer.valueOf(size));
        p.put("offset", Integer.valueOf(page * size));
        return productDao.findProductsPaged(p);
    }

    public Map<String, Object> findOptionById(long optionId) {
        return productDao.findOptionById(optionId);
    }

    public int countOnSale() {
        return productDao.countOnSale();
    }
}
