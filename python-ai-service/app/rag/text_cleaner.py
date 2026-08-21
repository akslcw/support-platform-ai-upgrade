import re

def clean_text(text: str) -> str:
    # 统一换行：\r\n、\r 统一为 \n
    text = text.replace("\r\n", "\n").replace("\r", "\n")    
    
    # 去掉全文首尾空白
    text = text.strip()

    # 连续三个及以上空行压缩为最多两个空行
    # 三个空行 = 4 个连续 \n，两个空行 = 3 个连续 \n
    text = re.sub(r"\n{4,}","\n\n\n",text)

    # 不压缩水平空白，保留 Markdown 标题、列表、代码块缩进与段落
    return text
