from lxml import etree

with open("douban.html","r",encoding="utf-8") as f:
    html = f.read()
    tree = etree.HTML(html)
    # 定位
    element = tree.xpath('//div[@id="content"]/h1/text()')
    # element = tree.xpath('//h1/text()')
    print(element)
