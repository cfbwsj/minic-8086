## 语义动作说明



Thunk (a) -> identifier(b) ArrayDimensions(c)

```
{
	c.ndims为null -> a.place = b.place, a.ndims = [],a.typel = 1
    c.ndims不为null -> a.place = b.place, a.ndims = c.ndims,a.typel=1
}
属性说明：
Thunk：
	place：代表指向符号表的指针
	ndims: 如果是数组，则代表数组的各维度信息
	typel: 0表示指向常量表的指针，1表示指向变量表的指针
至于其他非终结符的属性则在其对应的产生式中介绍
```

Thunk(a) -> ConstValue(b)

```
{
	a.place = b.place
    a.ndims = []
    a.typel = 0
}
```



Operation (a) -> +

```
{
	a.type = "+"	
}
属性介绍:
Operation:
	type:运算符的类型
```



Operation (a) -> -

```
{
	a.type = "-"	
}
```



Operation(a) -> *

```
{
	a.type = "*"
}
```

Operation(a) -> /

```
{
	a.type = "/"
}
```



Operation (a) -> %

```
{
	a.type = "%"
}
```



\# 语句

```
Sentences属性说明
codes:存储语句产生的四元式
nextList:用于布尔运算相关的值的传递
```



Sentences(a) -> Sentence(b) Sentences(c)

```
{
	a.codes = b.codes + c.codes;
	a.nextList = ?代写
}
```



Sentences(a) -> $

```
{
	a.codes = []
	a.nextList = ?代写
}
```



```
Sentece属性说明
codes :存储语句产生的四元式
nextList:和Senteces中对应的属性一个作用
```



Sentence (a)-> Control (b)

````
{
	a.codes = b.codes
	a.nextList = ?
}
````



Sentence (a) -> Declaration (b)

```
{
	a.cods = b.codes
	a.nextList = ?
}
```



Sentence (a)->  Bool_express(b)

```
{
	a.codes = b.codes
	a.nextList = ?
}
```



Sentence (a)-> return ConstValue (b) ;

```
{
	a.codes = []
	a.nextList = ?
}
```



Sentence (a) -> { Sentences (b)}

```
{
	a.codes = b.codes
	a.nextList = ？
}
```



Sentence(a) -> Printf(b)

```
{
	a.codes = b.codes
	///
}
```



Sentence (a)-> Assigns(b) ;

```
{
	a.codes = b.codes
	///
}
```



Sentence (a)-> Scanf (b)

```
{
	a.codes = b.codes
	///
}
```



```
Scanf属性说明
codes:四元式集合
```



Scanf(a) -> scanf(b) ( <string> , Ids (c)) ;

```
{
	for id in Ids:
		if(id 是普通类型变量){
			a.codes.add("[read,/,/,id.place]")
		}
		else if(id是数组变量){
			a.codes.add("[read,id.ndims,/,id.place]")
		}
}
```



````
Ids属性说明
places:存储符号表地址集合
types:指向常量表or变量表的集合
ndimsArr:一个数组，每一个元素存储着数组变量的维度信息
````



Ids (a)-> Id (b)

```
{
	a.places.add(b.place)
    a.types.add(b.type)
    a.ndimArr.add(b.ndims)
}
```



Ids (a) -> Ids (b), Id(c)

```
{
	a.places.add(b.places).add(c.place)
	a.types.add(b.types).add(c.type)
	a.ndimArr.add(b.ndimArr).add(c.ndims)
}
```



```
Id属性说明:
place:指向符号表的指针
type:指针的类型：指向变量表 or 常量表
ndims:如果是数组标识符，则存储相应的维度信息
```



Id (a)-> & identifier (b) ArrayDimensions (c)

```
{
	a.place = b.place
	a.type = 1
	a.ndims = c.ndims 
}
```

```
Declaration属性说明
codes:四元式集合
```



\# 声明语句
Declaration (a) -> VarType (b) Next (c) ;

```
a.codes = c.codes
```



```
Next属性说明
codes:四元式集合
```



Next (a) -> identifier (b) , Next (c)

```
{
	a.codes = c.codes
}
```



Next (a) -> identifier (b) = Declaration_value (c) Next_small (d)

````
{
	a.codes.add(c.codes)
	a.codes.add("[:=,c.place,/,b.place]")
	a.codes.add(d.codes)
}
````



Next (a)-> identifier(b) ArrayDimensions (c)

```
{
	if(c.ndims.isEmpty){
		// 给b指向的符号项添加类型信息
	}
	else{
		// 给b指向的符号添加信息：数组的维度信息，类型信息
	}
	a.codes = []
}
```

````
ArrayDimensions 的属性信息
ndims:一个数组，下标为维度，，值为对应的维度大小
````



ArrayDimensions (a) -> ArrayDimensions (b) [ <int> (c)]

````
{
		a.ndims.add(b.ndims)
		a.ndims.add(c.value)
}
````



ArrayDimensions (a) -> [ <int> (b) ]

```
{
	a.ndims.add(b.value)
}
```



ArrayDimensions (a) -> $

```
{
	a.ndims = []
}
```



```
Next_small属性说明
codes:四元式集合
```



Next_small (a)  -> , Next (b)

```
{
	a.codes = b.codes
}
```



Next_small (a) -> $

```
{
	a.codes = []
}
```



````
VarType属性说明
type:类型信息，如：int,char等
````



\# 声明的变量类型
VarType (a) -> int

```
{
	a.type = "int"
}
```



VarType (a) -> float

```
{
	a.type = "float"
}
```



VarType (a) -> char

```
{
	a.type = "char"
}
```



VarType (a) -> int36

````
{
	a.type = "int36"
}
````



VarType (a) -> string

```
{
	a.type = "string"
}
```



VarType (a) -> double

```
{
	a.type = "double"
}
```



```
Printf属性文法
codes:四元式集合
```



\# 输出语句
Printf (a) -> printf (b) ( <string> , Formats (c) ) ;

```
{
	for f : Formats{
		if(f.type == 1){
			a.codes.add("write",f.place,/,/)
		}
		else if(f.type == 0){
			// 生成相应的四元式，详细见具体实现
		}
	}
}
```



Printf （a)  -> printf (b) ( <string> (c)) ;

````
{
	codes.add("swrite",c,/,/)
}
````



```
Formats属性说明
codes:四元式集合
places:指向符号表的指针的集合
type:相应的指针类型集合
```



Formats (a) -> Format (b)

```
{
	a.codes = b.codes
	a.places.add(b.place)
	a.type.add(b.type)
}
```



Formats (a) -> Formats (b) , Format (c)

````
{
	a.codes.add(b.codes,c.codes)
	a.places.add(b.places,c.place)
	a.type.add(b.type,c.type)
}
````



````
Format属性说明
codes:四元式集合
place:指向符号表的指针
type:指针类型
````



Format （a） -> Declaration_value (b)

```
a.codes = b.codes
```



````
Assigns属性说明
codes:四元式集合
````



Assigns (a) -> identifier (b) ArrayDimensions (c) Assign (d)

```
{
	if(c.ndims.isEmpty()){
		a.codes.add("[d.type,1,/,b.place]")
	}else{
		a.codes.add("[d.type,1,c.ndims,b.place]")
	}
}
```



Assigns (a) -> identifier (b) ArrayDimensions (c) = Declaration_value (d)

```
{
	if(c.ndims.isEmpty()){
		a.codes.add("[:=,d.place,/,b.place]")
	}
	else{
		a.codes.add("[[]:=,d.place,c.ndims,b.place]")
	}
}
```



Assigns (a) -> $

```
{
	a.codes = []
}
```



````
Assign属性说明
type:代表++或者--
````



Assign -> ++

```
{
	Assign.type = "++"
}
```



Assign -> --

```
{

	Assign.type = "--"

}
```



```
Declaration_value属性说明
place:
type
codes
```



Declaration_value (a) -> Declaration_value (b) Operation (c) Declaration_value (d)

```
{
	a.place = new Temp()
	a.codes.add(b.codes,d.codes)
	a.codes.add("[c.type,b.place,c.place,a.place]")
	a.type = 1
}
```



Declaration_value (a) -> - Declaration_value (b)

```
{
	a.place = new Temp()
	a.type = b.type
	a.codes.add(b.codes)
	a.codes.add("[-,b.place,/,a.place]")
}
```



Declaration_value (a) -> ( Declaration_value ) (b)

```
{
	a.type = b.type
	a,place = b.place
	a,codes = b.codes
}
```



Declaration_value (a) -> identifier (b) ArrayDimensions (c)

```
{
	if(c.ndims.isEmpty()){
		a.place = b.place
		a.type = 1
		a.codes = []
	}	
	else{
		a.place = new Temp()
		a.type = 1
		a.codes.add("[:=[],b.place,c.ndims,a.place]")
	}
}
```



Declaration_value (a) -> ConstValue (b)

```
{
	a.type = 0
	a.place = b.place
	a.codes = []
}
```





```
ConstValue属性说明
place
```



ConstValue -> <int>

```
{
	将常量加入常量表,
	并有ConstValue.place = 生成的地址
	// 以下关于ConstValue的产生式一样的道理
}
```



ConstValue -> <float>
ConstValue -> <int36>
ConstValue -> <string>
ConstValue -> <char>

````
Operation_compare属性说明
type:如:==
````



Operation_compare （a）-> ==

```{
a.type = "=="
a的其余产生式类似
```



Operation_compare -> !=
Operation_compare -> >
Operation_compare -> <
Operation_compare -> >=
Operation_compare -> <=
