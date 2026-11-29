package com.queensgallery.service

import com.queensgallery.exception.BadRequestException
import com.queensgallery.exception.RecordAlreadyExistException
import com.queensgallery.exception.UnableToLocateRecordException
import com.queensgallery.model.entity.Product
import com.queensgallery.model.entity.ProductContent
import com.queensgallery.model.entity.ProductOption
import com.queensgallery.model.request.ProductCreateRequest
import com.queensgallery.model.request.ProductOptionRequest
import com.queensgallery.model.request.ProductUpdateRequest
import com.queensgallery.model.response.BaseDataResponse
import com.queensgallery.model.response.ProductOptionResponse
import com.queensgallery.model.response.ProductResponse
import com.queensgallery.repository.database.ProductRepository
import org.springframework.stereotype.Service

@Service
class ProductService(
    private val productRepository: ProductRepository,
    private val imageUploadService: ImageUploadService,
) {

    fun create(request: ProductCreateRequest): BaseDataResponse {
        val product = Product(
            productCode = slug(request.name),
            productName = request.name.trim(),
            productCategory = request.category.trim(),
            productBlurb = request.blurb?.trim()?.ifEmpty { null },
            productArt = request.art,
            productImageUrl = imageUploadService.checkImageUrl(request.imageUrl),
            productVisible = request.visible,
        )
        val created = productRepository.create(product, toOptions(request.options), toContents(request.contents))
            ?: throw RecordAlreadyExistException("A product with this name already exists.")
        return BaseDataResponse("00", "Product created.", assemble(listOf(created)).single())
    }

    fun read(productId: Int, includeHidden: Boolean = false): BaseDataResponse {
        val product = productRepository.readById(productId)?.takeIf { includeHidden || it.productVisible == true }
            ?: throw UnableToLocateRecordException("Product not found.")
        return BaseDataResponse("00", "Success", assemble(listOf(product)).single())
    }

    fun list(includeHidden: Boolean = false): BaseDataResponse {
        val products = productRepository.readAll().filter { includeHidden || it.productVisible == true }
        return BaseDataResponse("00", "Success", assemble(products))
    }

    fun update(request: ProductUpdateRequest): BaseDataResponse {
        val product = Product(
            productId = request.productId,
            productName = request.name.trim(),
            productCategory = request.category.trim(),
            productBlurb = request.blurb?.trim()?.ifEmpty { null },
            productArt = request.art,
            productImageUrl = imageUploadService.checkImageUrl(request.imageUrl),
            productVisible = request.visible,
        )
        val updated = productRepository.update(product, toOptions(request.options), toContents(request.contents))
            ?: throw UnableToLocateRecordException("Product not found.")
        return BaseDataResponse("00", "Product updated.", assemble(listOf(updated)).single())
    }

    /** New sizes get a code from their name; existing ones keep theirs, so carts and old orders still match. */
    private fun toOptions(options: List<ProductOptionRequest>): List<ProductOption> {
        val built = options.mapIndexed { index, option ->
            ProductOption(
                productOptionCode = option.code?.trim()?.ifEmpty { null } ?: slug(option.label),
                productOptionLabel = option.label.trim(),
                productOptionPrice = option.price,
                productOptionSortOrder = index + 1,
            )
        }
        val codes = built.map { it.productOptionCode!!.lowercase() }
        if (codes.toSet().size != codes.size) throw BadRequestException("Two sizes have the same name.")
        return built
    }

    private fun toContents(contents: List<String>): List<ProductContent> =
        contents.map { it.trim() }.filter { it.isNotEmpty() }.mapIndexed { index, line ->
            ProductContent(productContentName = line, productContentSortOrder = index + 1)
        }

    private fun assemble(products: List<Product>): List<ProductResponse> {
        val ids = products.mapNotNull { it.productId }
        val options = productRepository.readOptions(ids).groupBy { it.productOptionProductId }
        val contents = productRepository.readContents(ids).groupBy { it.productContentProductId }
        return products.map { p ->
            ProductResponse(
                productId = p.productId,
                code = p.productCode,
                name = p.productName,
                category = p.productCategory,
                blurb = p.productBlurb,
                art = p.productArt,
                imageUrl = p.productImageUrl,
                visible = p.productVisible,
                options = options[p.productId].orEmpty().map {
                    ProductOptionResponse(it.productOptionId, it.productOptionCode, it.productOptionLabel, it.productOptionPrice)
                },
                contents = contents[p.productId].orEmpty().mapNotNull { it.productContentName },
            )
        }
    }

    companion object {
        /** "Rich Fruity Christmas Cake" → "rich-fruity-christmas-cake"; "6\" round" → "6-round". */
        fun slug(text: String): String =
            text.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifEmpty { "item" }.take(60)
    }
}
