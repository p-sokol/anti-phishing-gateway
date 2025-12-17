Wypchnięcie obrazu

```shell

docker tag d62f92d23658 ptrskx/anti-phishing-gateway:latest
docker push ptrskx/anti-phishing-gateway:latest
```

Uruchomienie  
```shell

docker pull psokol/anti-phishing-gateway:latest
docker run -d -p 8080:8080 -v "${PWD}/data:/app/data" ptrskx/anti-phishing-gateway:latest
```

Uruchomienie lokalnie
```shell

docker run -d -p 8080:8080 --mount destination=/data fe3de7113e80
```

Założenia:
- SMS-y pobieramy z topicu `sms-source`
- W wiadomości może się znajdować wiecej niż jeden link
- Blokujemy wiadomości jeżeli jeżeli jedno z zagrożeń jest wyższe równe confidence-threshold=HIGHER
- Zablokowane wiadomości odfiltrowujemy pozostałe trafiają na topic `filtered-sms-sink`
- Rejestracja i rezygnacja z usługi odbywa się poprzez wysłąnie wiadomości SMS o treści START, STOP

Testowanie:
- wysyłanie wiadomości sms
http://localhost:8080/swagger-ui/index.html#/sms-message-controller/postSmsMessage
- Najpierw rejestrujemy numer do usługi np { "sender": "48790000789", "recipient": "666", "message": "START" }
- Następnie testujemy filtrowanie { "sender": "48123", "recipient": "48790000789", "message": "https://www.m-bonk.pl.ng/personal-data" }
- Logi aplikacji z opcją follow