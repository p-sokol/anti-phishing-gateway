Wypchnięcie obrazu

```shell

docker tag fe3de7113e80 ptrskx/anti-phishing-gateway:latest
docker push ptrskx/anti-phishing-gateway:latest
```

Uruchomienie  
```shell

docker pull psokol/anti-phishing-gateway:latest
docker run -d -p 8080:8080 --mount destination=/data psokol/anti-phishing-gateway
```

Uruchomienie lokalnie
```shell

docker run -d -p 8080:8080 --mount destination=/data fe3de7113e80
```

