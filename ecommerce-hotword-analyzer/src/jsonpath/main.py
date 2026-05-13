import jsonpath

info = {
    "store":{
        "color":"blue",
        "book":[],
        "bicycle":{
            "color":"red",
            "price":79.95
        }
    }
}
print(info["store"]["bicycle"]["color"])

color = jsonpath.jsonpath(info,'$..color')
print(color)