def dot_product(left: list[float], right: list[float]) -> float:
    """ 计算两个向量点积 """
    if not left or not right:
        raise ValueError("向量不能为空")
    if len(left) != len(right):
        raise ValueError("向量长度不一致")

    return sum(a * b for a, b in zip(left, right))
