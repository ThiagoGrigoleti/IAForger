package com.iaforge.IAForger.model;

import java.util.List;

public interface ProductManagementDAO {
    List<ProductGeneral> getAllProducts();
    ProductGeneral getProductById(Long id);
    ProductGeneral getProductByName(String name);
    boolean addProduct(ProductGeneral productGeneral);
    boolean updateProduct(ProductGeneral product);
    boolean deleteProduct(Long id);
    boolean updateProductCategory(Long id, String newCategory);

}
