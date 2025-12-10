## Sample Requests for Reviews

### POST
`POST http://localhost:8010/amenities/309560419/reviews`

request body:
```json
{
"userName": "Jane Doe",
"comment": "Great neapolitan pizza! Service was a bit slow, but the food made up for it.",
"stars": 4
}
```
### GET single review
`POST http://localhost:8010/amenities/3037799597/reviews`

request body:
```json
{
"userName": "Eva Schneider",
"comment": "Charming place with a great view. Service could be faster.",
"stars": 3
}
```
`GET http://localhost:8010/amenities/3037799597/reviews/1`

### GET review collection
`POST http://localhost:8010/amenities/5118489224/reviews`

request body:
```json
{
"userName": "Julia Meier",
"comment": "Fantastic burgers, juicy and well-seasoned!",
"stars": 5
}
```

`POST http://localhost:8010/amenities/5118489224/reviews`

request body:
```json
{
"userName": "Nina Fischer",
"comment": "The fries were crispy, but the place was a bit noisy.",
"stars": 3
}
```

`POST http://localhost:8010/amenities/5118489224/reviews`

request body:
```json
{
"userName": "Mia Weber",
"comment": "Great value for money. Staff was friendly and quick.",
"stars": 4
}
```

`GET http://localhost:8010/amenities/5118489224/reviews`

### PATCH
`POST http://localhost:8010/amenities/9983618241/reviews`

request body:
```json
{
"userName": "Maria Musterfrau",
"comment": "Great neapolitan pizza! Service was a bit slow, but the food made up for it.",
"stars": 4
}
```

### PUT

`POST http://localhost:8010/amenities/861376630/reviews`

request body:
```json
{
"userName": "Anna Beispiel",
"comment": "My favourite ice cream place in town. Always a delight!",
"stars": 4
}
```
`PUT http://localhost:8010/amenities/861376630/reviews/1`

request body:
```json
{
"userName": "Anna Sample",
"comment": "My favourite ice cream place in town. Always a delight! Tried the new mango flavor, and it was fantastic.",
"stars": 5
}
```
### DELETE single review

`POST http://localhost:8010/amenities/3532900151/reviews`

request body:
```json
{
"userName": "Clara Schmidt",
"comment": "Lovely atmosphere and friendly staff. The burger was amazing!",
"stars": 5
}
```

`DELETE http://localhost:8010/amenities/3532900151/reviews/1`


### DELETE all reviews

`POST http://localhost:8010/amenities/7961811298/reviews`

request body:
```json
{
"userName": "Laura Müller",
"comment": "The coffee was rich and smooth. Definitely recommend!",
"stars": 4
}
```

`POST http://localhost:8010/amenities/7961811298/reviews`

request body:
```json
{
"userName": "Sophie Bauer",
"comment": "Cute little café. Loved the cheesecake.",
"stars": 5
}
```
`DELETE http://localhost:8010/amenities/7961811298/reviews`

### GET ranking
`POST http://localhost:8010/amenities/4197978683/reviews`

request body:
```json
{
"userName": "Lea Fischer",
"comment": "Absolutely the best kebab in town! Perfectly grilled meat and fresh veggies.",
"stars": 5
}
```
`POST http://localhost:8010/amenities/4197978683/reviews`

request body:
```json
{
"userName": "Sophie Weber",
"comment": "Really tasty kebab. Bread was soft and sauce was great. Would come again.",
"stars": 4
}
```

`POST http://localhost:8010/amenities/4197978683/reviews`

request body:
```json
{
"userName": "Clara Schmidt",
"comment": "Kebab was okay. Nothing special, meat was slightly dry, but still edible.",
"stars": 4
}
```
`POST http://localhost:8010/amenities/266479021/reviews`

request body:
```json
{

    "userName": "Mia Bauer",
    "comment": "Not very impressed. Meat tasted a bit old, and vegetables were soggy.",
    "stars": 2
}
```

`POST http://localhost:8010/amenities/266479021/reviews`

request:
```json
{
"userName": "Hannah Richter",
"comment": "Disappointing experience. Meat was overcooked and sauce lacked flavor.",
"stars": 2
}
```

`POST http://localhost:8010/amenities/266479021/reviews`

request body:
```json
{
"userName": "Sarah Klein",
"comment": "Kebab was fine, but nothing special. The bread was a bit chewy.",
"stars": 3
}
```

`POST http://localhost:8010/amenities/266479021/reviews`

request body:
```json
{
"userName": "Emma Müller",
"comment": "Terrible kebab experience. Meat was cold, sauce tasted strange, and service was rude.",
"stars": 1
}
```

`POST http://localhost:8010/amenities/266479021/reviews`

request body:
```json
{
"userName": "Lena Hoffmann",
"comment": "Absolutely delicious kebab! Juicy meat, fresh vegetables, and the sauce is perfect.",
"stars": 5
}
```


`GET http://localhost:8010/amenities/ranking?type=fast_food&rankingOrder=desc&x=15.4592892&y=47.0587632`



