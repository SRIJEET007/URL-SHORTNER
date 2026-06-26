package url_shortner.kazu.urlshortener.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import url_shortner.kazu.urlshortener.model.ShortUrl;

public interface ShortUrlRepository extends MongoRepository<ShortUrl, String> {

    boolean existsByShortCode(String shortCode);

    Optional<ShortUrl> findByShortCode(String shortCode);
}
