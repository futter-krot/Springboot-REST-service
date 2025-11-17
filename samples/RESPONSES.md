# Responses samples

## Notes

* `name` can be extracted from the key-value pairs of the tags
* `length` can be calculatad from the geometry
* `geom` is the GeoJSON of the loaded geometry (A0: copy the response from one of the samples, the easiest is a point, A1: JTS has this functionality built-in)
* `tags` is just a map from String to String

## Amenities

`GET http://localhost:8010/amenities?point.x=15.44679&point.y=47.06646&point.d=100&take=2&amenity=restaurant`

```json
{
	"entries": [
		{
			"name": "Athen",
			"id": 291464594,
			"geom": {
				"type": "Point",
				"coordinates": [
					15.446455,
					47.066807
				],
				"crs": {
					"type": "name",
					"properties": {
						"name": "EPSG:0"
					}
				}
			},
			"tags": {
				"note": "Tür zum Raucherbereich stand ständig offen, deshalb 'separated'.",
				"wheelchair": "no",
				"amenity": "restaurant",
				"addr:country": "AT",
				"check_date:opening_hours": "2023-04-26",
				"cuisine": "greek",
				"contact:email": "restaurant.athen1992@gmail.com",
				"addr:postcode": "8010",
				"addr:city": "Graz",
				"diet:vegetarian": "yes",
				"addr:housenumber": "9",
				"contact:phone": "+43 316 816111",
				"indoor_seating": "yes",
				"smoking": "separated",
				"name": "Athen",
				"opening_hours": "Mo-Sa 11:00-24:00; PH,Su 17:00-24:00",
				"addr:street": "Schlögelgasse",
				"outdoor_seating": "no",
				"contact:website": "https://restaurant-athen-graz.eatbu.com/"
			},
			"type": "restaurant"
		},
		{
			"name": "Dim Sum",
			"id": 1618928383,
			"geom": {
				"type": "Point",
				"coordinates": [
					15.447004,
					47.06662
				],
				"crs": {
					"type": "name",
					"properties": {
						"name": "EPSG:0"
					}
				}
			},
			"tags": {
				"amenity": "restaurant",
				"addr:country": "AT",
				"cuisine": "asian",
				"addr:postcode": "8010",
				"takeaway": "yes",
				"addr:city": "Graz",
				"addr:housenumber": "2",
				"indoor_seating": "yes",
				"smoking": "separated",
				"name": "Dim Sum",
				"opening_hours": "Tu-Fr 11:00-15:00,17:00-22:00; Sa,Su 11:00-22:00",
				"addr:street": "Dietrichsteinplatz",
				"outdoor_seating": "no"
			},
			"type": "restaurant"
		}
	],
	"paging": {
		"skip": 0,
		"take": 2,
		"total": 3
	}
}
```

## Amenity by ID

`GET  http://localhost:8010/amenities/1765378024`

```json
{
	"name": "",
	"id": 1765378024,
	"geom": {
		"type": "Point",
		"coordinates": [
			15.466168,
			47.055058
		],
		"crs": {
			"type": "name",
			"properties": {
				"name": "EPSG:0"
			}
		}
	},
	"tags": {
		"amenity": "bicycle_parking",
		"bicycle_parking": "stands",
		"covered": "yes",
		"source": "survey",
		"capacity": "38"
	},
	"type": "bicycle_parking"
}
```

## Roads

`GET http://localhost:8010/roads?bbox.tl.x=15.45534&bbox.tl.y=47.05938&bbox.br.x=15.46127&bbox.br.y=47.05709&road=residential&take=1`

```json
{
  "entries": [
    {
      "name": "Sandgasse",
      "id": 32685265,
      "geom": {
        "type": "LineString",
        "coordinates": [
          [
            15.45578,
            47.058266
          ],
          [
            15.456056,
            47.058384
          ],
          [
            15.456229,
            47.058456
          ]
        ],
        "crs": {
          "type": "name",
          "properties": {
            "name": "EPSG:0"
          }
        }
      },
      "tags": {
        "sidewalk": "separate",
        "surface": "asphalt",
        "lit": "yes",
        "maxspeed": "30",
        "name": "Sandgasse",
        "width": "6.5",
        "parking:lane:right": "parallel",
        "highway": "residential"
      },
      "type": "residential",
      "child_ids": [
        21099615,
        20832686,
        361348254
      ]
    }
  ],
  "paging": {
    "skip": 0,
    "take": 1,
    "total": 6
  }
}
```

## Road By ID

`GET http://localhost:8010/roads/5113075`

```json
{
  "name": "Süd Autobahn",
  "id": 5113075,
  "geom": {
    "type": "LineString",
    "coordinates": [
      [
        15.473895,
        47.016022
      ],
      [
        15.473071,
        47.015839
      ]
    ],
    "crs": {
      "type": "name",
      "properties": {
        "name": "EPSG:0"
      }
    }
  },
  "tags": {
    "note": "maxspeed is shown on matrix display, but fixed always 100 kmh",
    "surface": "asphalt",
    "maxspeed": "100",
    "source:maxspeed": "VO IG-L Feldkirchen https://www.ris.bka.gv.at/GeltendeFassung.wxe?Abfrage=LrStmk&Gesetzesnummer=20001351",
    "layer": "3",
    "oneway": "yes",
    "int_ref": "E 59;E 66",
    "ref": "A2",
    "lanes": "3",
    "name": "Süd Autobahn",
    "bridge": "yes",
    "placement": "right_of:1",
    "highway": "motorway",
    "maxspeed:variable": "no"
  },
  "type": "motorway",
  "child_ids": [
    35136721,
    20949405
  ]
}
```

## Routing

`GET http://localhost:8010/route?from=20929584&to=6137492613&weighting=time`

```json
{
    "length": 1700.7790752426804,
    "time": 2.9132823922874223,
    "roads": [
        {
            "name": "Inffeldgasse",
            "id": 28790006,
            "geom": {
                "type": "LineString",
                "coordinates": [
                    [
                        15.463949,
                        47.059846
                    ],
                    [
                        15.463986,
                        47.05986
                    ],
                    [
                        15.464216,
                        47.059947
                    ],
                    [
                        15.464289,
                        47.059985
                    ]
                ],
                "crs": {
                    "type": "name",
                    "properties": {
                        "name": "EPSG:0"
                    }
                }
            },
            "tags": {
                "sidewalk": "both",
                "sidewalk:both:surface": "asphalt",
                "surface": "asphalt",
                "lit": "yes",
                "lanes": "2",
                "maxspeed": "30",
                "name": "Inffeldgasse",
                "highway": "service"
            },
            "type": "service",
            "child_ids": [
                6137492613,
                21298441,
                6137492615,
                1224656471
            ]
        },
        //...
    ]
}
```

## Landuse

`GET http://localhost:8010/usage?bbox.tl.x=15.44967525394921&bbox.tl.y=47.07030450952097&bbox.br.x=15.466605357251211&bbox.br.y=47.06556178619343`

```json
{
    "area": 678142.9003042511,
    "usages": [
        {
            "type": "garages",
            "share": 9.468182105592338E-4,
            "area": 642.0780473695199
        },
        {
            "type": "commercial",
            "share": 0.0011192613283278604,
            "area": 759.0191233906439
        },
        {
            "type": "greenfield",
            "share": 0.002092545158205973,
            "area": 1419.0446426034164
        },
        {
            "type": "construction",
            "share": 0.0048348188071944504,
            "area": 3278.6980483563843
        },
        {
            "type": "grass",
            "share": 0.004878602855572963,
            "area": 3308.389889910851
        },
        {
            "type": "farmland",
            "share": 0.00606824885837133,
            "area": 4115.139880583894
        },
        {
            "type": "forest",
            "share": 0.011835301511327603,
            "area": 8026.025692866987
        },
        {
            "type": "education",
            "share": 0.028428335921547407,
            "area": 19278.474172661685
        }
    ]
}
```

## Sample Requests and Responses for Reviews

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

response:
```json
{
"id": 1,
"userName": "Jane Doe",
"comment": "Great neapolitan pizza! Service was a bit slow, but the food made up for it.",
"stars": 4,
"date": "2025-09-28"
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
response:
```json
{
"id": 1,
"userName": "Eva Schneider",
"comment": "Charming place with a great view. Service could be faster.",
"stars": 3,
"date": "2025-09-28"
}
```

`GET http://localhost:8010/amenities/3037799597/reviews/1`

response:
```json
{
"id": 1,
"userName": "Eva Schneider",
"comment": "Charming place with a great view. Service could be faster.",
"stars": 3,
"date": "2025-09-28"
}
```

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

response:
```json
{
"id": 1,
"userName": "Julia Meier",
"comment": "Fantastic burgers, juicy and well-seasoned!",
"stars": 5,
"date": "2025-09-28"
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

response:
```json
{
"id": 2,
"userName": "Nina Fischer",
"comment": "The fries were crispy, but the place was a bit noisy.",
"stars": 3,
"date": "2025-09-28"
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

response:
```json
{
"id": 3,
"userName": "Mia Weber",
"comment": "Great value for money. Staff was friendly and quick.",
"stars": 4,
"date": "2025-09-28"
}
```

`GET http://localhost:8010/amenities/5118489224/reviews`

response:
```json
{
  "reviews": [
    {
      "id": 1,
      "userName": "Julia Meier",
      "comment": "Fantastic burgers, juicy and well-seasoned!",
      "stars": 5,
      "date": "2025-09-29"
    },
    {
      "id": 2,
      "userName": "Nina Fischer",
      "comment": "The fries were crispy, but the place was a bit noisy.",
      "stars": 3,
      "date": "2025-09-29"
    },
    {
      "id": 3,
      "userName": "Mia Weber",
      "comment": "Great value for money. Staff was friendly and quick.",
      "stars": 4,
      "date": "2025-09-29"
    }
  ]
}
```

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
response:
```json
{
"id": 1,
"userName": "Maria Musterfrau",
"comment": "Great neapolitan pizza! Service was a bit slow, but the food made up for it.",
"stars": 4,
"date": "2025-09-28"
}
```

`PATCH http://localhost:8010/amenities/9983618241/reviews/1`

request body:
```json
{
"comment": "Short update: The pizza was still great, but the service improved significantly on my second visit!",
"stars": 5
}
```
response:
```json
{
"id": 1,
"userName": "Maria Musterfrau",
"comment": "Short update: The pizza was still great, but the service improved significantly on my second visit!",
"stars": 5,
"date": "2025-09-28"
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

response:
```json
{
"id": 1,
"userName": "Anna Beispiel",
"comment": "My favourite ice cream place in town. Always a delight!",
"stars": 4,
"date": "2025-09-28"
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
response:
```json
{
"id": 1,
"userName": "Anna Sample",
"comment": "My favourite ice cream place in town. Always a delight! Tried the new mango flavor, and it was fantastic.",
"stars": 5,
"date": "2025-09-28"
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
response:
```json
{
"id": 1,
"userName": "Clara Schmidt",
"comment": "Lovely atmosphere and friendly staff. The burger was amazing!",
"stars": 5,
"date": "2025-09-28"
}
```
`DELETE http://localhost:8010/amenities/3532900151/reviews/1`

response:
```json
{}
```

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
response:
```json
{
"id": 1,
"userName": "Laura Müller",
"comment": "The coffee was rich and smooth. Definitely recommend!",
"stars": 4,
"date": "2025-09-28"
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
response:
```json
{
"id": 2,
"userName": "Sophie Bauer",
"comment": "Cute little café. Loved the cheesecake.",
"stars": 5,
"date": "2025-09-28"
}
```

`DELETE http://localhost:8010/amenities/7961811298/reviews`

response:
```json
{}
```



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
response:
```json
{
"id": 1,
"userName": "Lea Fischer",
"comment": "Absolutely the best kebab in town! Perfectly grilled meat and fresh veggies.",
"stars": 5,
"date": "2025-09-29"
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

response:
```json
{
"id": 2,
"userName": "Sophie Weber",
"comment": "Really tasty kebab. Bread was soft and sauce was great. Would come again.",
"stars": 4,
"date": "2025-09-29"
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

response:
```json
{
"id": 3,
"userName": "Clara Schmidt",
"comment": "Kebab was okay. Nothing special, meat was slightly dry, but still edible.",
"stars": 4,
"date": "2025-09-29"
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

response:
```json
{
"id": 1,
"userName": "Mia Bauer",
"comment": "Not very impressed. Meat tasted a bit old, and vegetables were soggy.",
"stars": 2,
"date": "2025-09-29"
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

response:
```json
{
"id": 2,
"userName": "Hannah Richter",
"comment": "Disappointing experience. Meat was overcooked and sauce lacked flavor.",
"stars": 2,
"date": "2025-09-29"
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

response:
```json
{
"id": 3,
"userName": "Sarah Klein",
"comment": "Kebab was fine, but nothing special. The bread was a bit chewy.",
"stars": 3,
"date": "2025-09-29"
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

response:
```json
{
"id": 1,
"userName": "Emma Müller",
"comment": "Terrible kebab experience. Meat was cold, sauce tasted strange, and service was rude.",
"stars": 1,
"date": "2025-09-29"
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

response:
```json
{
"id": 2,
"userName": "Lena Hoffmann",
"comment": "Absolutely delicious kebab! Juicy meat, fresh vegetables, and the sauce is perfect.",
"stars": 5,
"date": "2025-09-29"
}
```

`http://localhost:8010/amenities/ranking?type=fast_food&rankingOrder=desc&x=15.4592892&y=47.0587632`

response:
```json

{
  "rankings": [
    {
      "overallScore": 0.8699419335076726,
      "averageStars": 4.3333335,
      "reviewCount": 3,
      "distance": 892.7618427441028,
      "amenityId": 4197978683
    },
    {
      "overallScore": 0.6142801429614471,
      "averageStars": 3.0,
      "reviewCount": 2,
      "distance": 2381.323802570193,
      "amenityId": 3047975633
    },
    {
      "overallScore": 0.5103479153500664,
      "averageStars": 2.3333333,
      "reviewCount": 3,
      "distance": 1532.3602717010988,
      "amenityId": 266479021
    }
  ]
}
```



## Errors

Any error you manually create should have the following very simple schema with a message of your choice (just return something that makes sense in this situation, for easier debugability!)

```json
{
	"message": "Did not find requested entity!"
}
```
