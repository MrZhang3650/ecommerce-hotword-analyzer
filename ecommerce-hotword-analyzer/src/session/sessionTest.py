import json

with open("test.json","r",encoding="utf-8") as f:
    data = f.read()
    # print(data)
    # print(type(data))

    #json转为字符串 字典
    data = json.loads(data)
    #带fp的方法可以直接读取文件，不需要.read()读取
    # json.load()
    # json.dump()
    # print(data)
    # print(type(data))
    # for item in data:
    #     print(item)
    #     print(type(item))

    #将python对象转为json字符串
    data = json.dumps(data)
    print(data)
    print(type(data))