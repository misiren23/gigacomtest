package io.misiren.gigacom.task.exception;

/**
 * Провайдер отработал штатно, но адрес не удалось геокодировать
 * (пустой результат / координаты не определены). Это не сбой шлюза,
 * а осмысленный бизнес-исход, поэтому маппится на 422, а не на 5xx.
 */
public class GeocoderNotFoundException extends GeocodingException {

    public GeocoderNotFoundException(String provider, String message) {
        super(provider, message);
    }
}
