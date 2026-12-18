# Java 语法手册

用 JavaScript／TypeScript 对照学习 Java。正文覆盖 **Java 21 的正式语法类别**，后面补上 Java 22–27 的语法变化和少见写法。常用语法给出能动手改的例子。JDK 类库和 Spring 各有单独的速查区。

| 想查什么 | 章节 |
| --- | --- |
| 文件、注释、字面量 | [程序结构与字面量](#程序结构与字面量) |
| 类型、转换、数组、运算符 | [类型数组与运算](#类型数组与运算) |
| 条件、循环、跳转、模式匹配 | [控制流与模式匹配](#控制流与模式匹配) |
| 方法、参数、重载 | [方法与参数](#方法与参数) |
| 类、接口、继承、枚举、record、sealed | [类与类型声明](#类与类型声明) |
| 类型参数、通配符、集合 | [泛型与集合](#泛型与集合) |
| 函数式接口、Lambda、方法引用 | [Lambda 与 Stream](#lambda-与-stream) |
| 异常、空值、自动关闭资源 | [异常与资源](#异常与资源) |
| 注解、包、导入、模块、少见修饰符 | [注解包模块与少见语法](#注解包模块与少见语法) |
| Java 22–27 和 Preview | [版本速查](#版本速查) |
| 日期、金额、并发 API、Spring | [标准库与后端阅读](#标准库与后端阅读) |

## 程序结构与字面量

下面是完整文件。其他独立的语句片段放进 `main`，方法或类型声明放进类体，`import` 写在类声明之前。含错误写法的行已用注释标出。

```java
// Main.java
public class Main {
    public static void main(String[] args) {
        System.out.println(args.length == 0 ? "Hello, Java" : args[0]);
    }
}
```

```sh
java -version
javac -version
javac Main.java     # 源码编译成字节码
java Main task-1    # 执行 main，输出 task-1
java Main.java task-1  # Java 11+ 也可直接启动单个源文件
```

先拆开读 `public static void main(String[] args)`。对这个传统入口，`public` 允许启动器访问，`static` 表示不用先创建 `Main` 对象，`void` 表示方法不返回值。`args` 类似 Node 脚本的命令行参数数组。`java Main task-1` 执行时，`args[0]` 是 `task-1`，所以三元表达式会选择它。

公开顶层类的文件名须一致。Java 源码由 `javac` 编译，JVM 负责执行。可以和前端的转译工具、浏览器或 Node 运行环境对照。现有项目有 Maven／Gradle Wrapper 时，通常在对应项目根目录运行 `./mvnw test` 或 `./gradlew test`。

```java
// 单行注释
/* 块注释，可跨行 */
/** Javadoc 文档注释，常贴在类或方法声明前。 */

int decimal = 1_000;
int binary = 0b1111;
int octal = 017;          // 15，前导 0 表示八进制
int hex = 0xF;            // 15
long milliseconds = 3_000L;
float weight = 0.5f;
double rate = 1.2e-3;
double hexFloat = 0x1.0p2; // 4.0，p 后是二进制指数

char letter = 'A';
char newline = '\n';
char sameLetter = '\u0041'; // Unicode 转义，在词法分析前处理
String escaped = "tab\tquote\"backslash\\";
String json = """
    {"status":"PENDING"}
    """;                 // Java 15+ 文本块，内容通常包含末尾换行
boolean active = true;
String absent = null;
```

标识符区分大小写。数字不能放在标识符开头，关键字不能用作普通名字。`var`、`record`、`yield`、`sealed`、`permits`、`when` 等在特定语法位置有作用。Java 使用双引号表示字符串，单引号表示一个 `char`，而 JS 两种引号都可表示字符串。文本块用于多行文本。

## 类型数组与运算

| 类别 | Java 类型 | 对照 JS／TS |
| --- | --- | --- |
| 有符号整数 | `byte`、`short`、`int`、`long`（8、16、32、64 位） | JS 的 `number` 没有这组定宽整数类型。前端接收大整数 ID 时可约定使用字符串。 |
| 浮点数 | `float`、`double`（32、64 位） | `double` 和 JS `number` 都用 64 位二进制浮点。 |
| 其他基本类型 | `char`、`boolean` | `char` 是一个 UTF-16 代码单元。布尔值只接受 `true` 或 `false`。 |
| 引用类型 | 类、接口、数组，包括 `String`、`Integer` 等 | 引用值可以是 `null`。Java 的本地未赋值变量不能读取。 |

```java
int retries = 2;
long wide = retries;             // 扩宽
int truncated = (int) 9.9;       // 9，显式缩窄，浮点转整数向零截断
byte wrapped = (byte) 130;       // -126，缩窄可能丢失高位
Integer boxed = retries;         // 装箱
int unboxed = boxed;             // 拆箱
Integer missing = null;
// int broken = missing;         // 运行时 NullPointerException
var ids = new java.util.ArrayList<String>(); // Java 10+，仍有静态类型
final int limit = 3;             // 只赋值一次
Object value = "task-1";
String taskId = (String) value;  // 类型不匹配时抛 ClassCastException
Class<String> type = String.class;
```

`var` 用于有初始化表达式的局部变量等位置，也可以写 Lambda 参数（Java 11+）。类字段、普通方法参数和返回类型要写类型。`var x = null` 无法推断。Java 字段和数组元素有默认值，比如 `0`、`false` 或 `null`，局部变量读取前须确定已赋值。

```java
int[] costs = {3, 8, 13};
int[] counters = new int[3];         // [0, 0, 0]
int[][] rows = {{1, 2}, {3}};        // 每一行可以不同长
String[] tags = new String[] {"ai", "java"};
int last = costs[costs.length - 1];  // 13
int[] copy = costs.clone();          // 复制数组，引用元素仍可共享
// costs[3] = 1;                      // ArrayIndexOutOfBoundsException
```

看前一个例子时，把**变量声明的类型**和**对象实际的类型**分开。`Object value = "task-1"` 让编译器按 `Object` 看待变量，里面仍然是 String 对象。要调用 `String` 特有的方法，可以先检查类型再转换。TS 的 `as string` 只改变类型检查结果，Java 的 `(String) value` 还会在运行时检查对象是否兼容。

Java 数组长度固定，用 `length`。List 用 `size()`，需要动态增删时通常选 List。Java 数组允许 `Object[] refs = new String[1]` 之类的赋值，但向它存入非字符串对象会抛 `ArrayStoreException`。

```java
int quotient = 5 / 2;                // 2
double ratio = 5 / 2.0;              // 2.5
int remainder = 5 % 2;               // 1
long total = 50_000L * 50_000;       // 2500000000，先按 long 运算
boolean valid = total > 0 && remainder != 0;
String label = valid ? "OK" : "EMPTY";

int n = 1;
int before = n++;                    // before=1，n=2
int after = ++n;                     // after=3，n=3
n += 2;                              // n=5
int signed = -8 >> 1;                // -4，保留符号
int unsigned = -8 >>> 1;             // 2147483644，左侧补 0
int mask = (1 << 3) | 1;             // 二进制 1001
int toggle = mask ^ 1;               // 8
int firstBit = toggle & 1;           // 0
int inverted = ~0;                   // -1

String a = new String("java");
String b = new String("java");
boolean sameObject = a == b;         // false
boolean sameText = java.util.Objects.equals(a, b); // true，也接受 null
```

| 从常用到少用 | 运算符和检查点 |
| --- | --- |
| 算术和一元 | `+ - * / %`，一元 `+ - ! ~`，前置／后置 `++ --`。字符串的 `+` 表示拼接。 |
| 关系和相等 | `< <= > >=`、`== !=`、`instanceof`。两个引用用 `==` 比身份，字符串比内容用 `equals`。Java 无 `===`。 |
| 布尔 | `&&`、`\|\|` 会短路。布尔值也可用 `&`、`\|`、`^`，两边都会求值。 |
| 位运算和移位 | `&`、`\|`、`^`、`~`、`<<`、`>>`、`>>>`。整数位掩码常用。 |
| 赋值与选择 | `=`、`+=`、`-=`、`*=`、`/=`、`%=`、`&=`、`\|=`、`^=`、`<<=`、`>>=`、`>>>=`、`条件 ? A : B`。复合赋值会按目标类型做必要转换。 |

**前端对照**。JS 的 `5 / 2` 得到 `2.5`。Java 先根据操作数类型计算，再把结果赋值，所以 `double x = 5 / 2` 得到 `2.0`，`5 / 2.0` 才得到 `2.5`。同理，`long x = 50_000 * 50_000` 会先按 `int` 运算并溢出。示例把其中一个操作数写成 `long`，让乘法本身按 `long` 进行。JS 位运算通常把 `number` 转为 32 位整数，Java 位运算还可处理 64 位 `long`。

## 控制流与模式匹配

### 条件、循环和跳转

```java
int[] duration = {3, 0, 8, -1};
int sum = 0;
for (int ms : duration) {          // 类似 for...of
    if (ms <= 0) {
        continue;
    } else if (ms > 100) {
        break;
    } else {
        sum += ms;
    }
}
for (int i = 0; i < duration.length; i++) {
    System.out.println(i + ": " + duration[i]);
}
int attempts = 0;
while (attempts < 2) {
    attempts++;
}
do {
    attempts--;
} while (attempts > 0);            // 先执行一次
System.out.println(sum);           // 11
```

第一段循环里，遇到 `0` 会跳过这一项，随后还能读到 `8`。如果把 `continue` 换成 `break`，就在 `0` 处退出，最终只得到 `3`。审查循环时，尤其要区分“这一条无效”和“后续都不用处理”。

`if`、`while` 和 `for` 的条件要求布尔表达式。TS 可以写 `if (items.length)`，Java 写 `if (items.length > 0)`。作用域由块 `{ ... }` 等结构限定。下面是带标签的跳转、空语句和断言。

```java
outer:
for (int row = 0; row < 2; row++) {
    for (int col = 0; col < 3; col++) {
        if (row == 0 && col == 0) continue outer; // 下一轮外层循环
        if (col == 1) break outer;    // 结束带标签的语句
    }
}
for (int i = 0; i < 3; i++);         // 分号是空语句，循环体为空
assert 2 + 2 == 4 : "unexpected sum"; // java -ea 才启用，适合内部断言
```

### switch、instanceof 和解构模式

```java
String status = "SUCCEEDED";
switch (status) {                    // 传统语句
    case "SUCCEEDED":
        System.out.println("完成");
        break;
    case "PENDING":
    case "RUNNING":
        System.out.println("进行中");
        break;
    default:
        System.out.println("其他");
}

String summary = switch (status) {   // Java 14+，作为表达式产生值
    case "PENDING", "RUNNING" -> "进行中";
    case "SUCCEEDED" -> {
        System.out.println("任务已结束");
        yield "完成";                // 从分支块交出值
    }
    default -> "其他";
};
```

传统冒号分支会继续执行后续分支，`break` 可以结束它。箭头分支不贯穿，也能用于 switch 语句。switch 表达式须覆盖所有情况。下例的 `instanceof` 类型模式从 Java 16 正式可用，record 模式和模式 switch 从 Java 21 正式可用。

```java
record Result(String status, int attempts) {}

Object input = new Result("SUCCEEDED", 2);
if (input instanceof String text && !text.isEmpty()) {
    System.out.println(text.trim());
}
String description = switch (input) {
    case null -> "缺失";
    case Result(String state, int tries) when tries > 1 ->
        state + "，尝试 " + tries + " 次";
    case Result(String state, int tries) -> state;
    case String text -> text.trim();
    default -> "未知类型";
};
System.out.println(description);     // SUCCEEDED，尝试 2 次
```

按例子走一遍。`input` 的实际对象是 `Result`，所以第一个 `if` 分支不执行。进入 `switch` 后，`Result(String state, int tries)` 绑定两个组件，`when tries > 1` 再检查次数。若把次数改成 `1`，就由下一条无守卫的 `Result` 分支返回状态。把宽泛模式放在前面，可能使更具体的后续分支无法通过编译。

普通 `default` 不处理 `null`。在支持 null 分支的 switch 中可显式写 `case null`。TS 的 `typeof`、判别联合与解构也能缩小类型或取字段，Java 的模式会按运行时类型匹配并绑定变量。

## 方法与参数

下例的声明放在类体内，可在 `main` 里调用。方法签名从左向右看修饰符、返回类型、名称、参数和可选的 `throws`。

```java
static long totalInCents(long price, int quantity) {
    if (price < 0 || quantity < 0) {
        throw new IllegalArgumentException("price and quantity must be non-negative");
    }
    return Math.multiplyExact(price, quantity);
}

static long totalInCents(long price) { // 重载，参数列表不同
    return totalInCents(price, 1);
}

static int sum(int... values) {        // 可变参数须位于参数列表最后
    int total = 0;
    for (int x : values) total += x;
    return total;
}

static void printDebug(boolean enabled) {
    if (!enabled) return;
    System.out.println("debug");
}

static void append(java.util.List<String> list) {
    list.add("task-2");                 // 修改共享对象
    list = new java.util.ArrayList<>(); // 只改变形参指向
}
```

`totalInCents(125, 3)` 得到 `375`，`sum(1, 2, 3)` 得到 `6`，也能传现有的 `int[]`。Java 像 JS 一样按值传参，对象参数复制的是引用值。`append(ids)` 执行 `add` 时，方法内外仍指向同一个列表，调用方能看到新增的 `task-2`。给形参重新赋值后，只有方法内的 `list` 指向新列表。看一个方法的副作用时，可以先找它修改的对象，再找其他调用方是否也持有这个对象。Java 重载由编译期参数类型匹配，单改返回类型无法形成重载。JS／TS 的默认参数在 Java 通常用重载表达，TS 的 `...args` 对应 Java 可变参数。

## 类与类型声明

### class、字段、构造器、继承与多态

保存为 `TaskDemo.java`，运行 `javac TaskDemo.java && java TaskDemo`，输出 `task-1: SUCCEEDED`。

```java
public class TaskDemo {
    enum Status { PENDING, RUNNING, SUCCEEDED, FAILED }

    interface TaskRunner {
        Status run(String prompt);
    }

    static abstract class Job {
        protected final String id;
        Job(String id) { this.id = id; }
        abstract Status execute(String prompt);
    }

    static final class Task extends Job {
        private final TaskRunner runner;
        private Status status = Status.PENDING;

        Task(String id, TaskRunner runner) {
            super(id);                    // 调用父类构造器
            this.runner = runner;
        }

        Task(String id) {
            this(id, new LocalRunner());  // 调用同类的另一个构造器
        }

        @Override
        Status execute(String prompt) {
            status = Status.RUNNING;
            status = runner.run(prompt);
            return status;
        }
    }

    static class LocalRunner implements TaskRunner {
        @Override
        public Status run(String prompt) {
            return prompt.trim().isEmpty() ? Status.FAILED : Status.SUCCEEDED;
        }
    }

    public static void main(String[] args) {
        Job job = new Task("task-1");
        System.out.println(job.id + ": " + job.execute("总结会议纪要"));
    }
}
```

`new Task("task-1")` 先通过 `this(...)` 委托给双参数构造器，由后者用 `super(id)` 初始化继承来的 `id`，再保留传进来的 `runner`。`Job job` 的声明决定调用方可以用哪些成员，实际的 `Task` 对象决定 `execute` 执行哪个实现。进到 `Task.execute` 后还会调用 `runner.run`，所以要了解执行行为，也要看它拿到的是本地实现还是别的实现。

| 读到 | 先看 |
| --- | --- |
| `this`、`new`、`super` | `this.field` 是当前实例字段。`new Task(...)` 创建对象。`super(...)` 调父类构造器，`super.method()` 调父类实现。 |
| `extends`、`implements`、`@Override` | 类单继承，可实现多个接口。普通实例方法根据运行时类型分派，所以上例的 `Job` 变量执行 `Task.execute`。TS 的接口通常按结构匹配，Java 类型关系由声明和继承确定。 |
| `public`、无修饰符、`protected`、`private` | 依次查公开访问、同包访问、同包与受限制的子类访问、类内部访问。模块还可能限制可见性。 |
| `static`、`final`、`abstract` | `static` 成员属于类。`final` 变量只能赋值一次，引用对象仍可修改，类似 JS `const`。`final` 方法不可重写，`final` 类不可继承。`abstract` 类不可直接实例化。 |

### interface、enum、record 和 sealed

```java
interface Named {
    String name();                                // 隐式 public abstract
    default String label() { return clean(name()); } // Java 8+
    static String fallback() { return "未命名"; }    // 通过 Named.fallback() 调用
    private String clean(String s) { return s.trim(); } // Java 9+
}

enum StatusCode {
    PENDING("pending"), SUCCEEDED("succeeded");

    private final String code;
    StatusCode(String code) { this.code = code; }
    public String code() { return code; }
}

record TaskResponse(String id, StatusCode status) implements Named { // Java 16+
    TaskResponse {                                 // 紧凑构造器
        java.util.Objects.requireNonNull(id);
        java.util.Objects.requireNonNull(status);
    }
    @Override public String name() { return id; }
}
```

```java
sealed interface Outcome permits Success, Failure, Other {}   // Java 17+
record Success(String result) implements Outcome {}
final class Failure implements Outcome {}
non-sealed class Other implements Outcome {}
```

`enum` 是运行时类型，枚举值可通过 `values()` 遍历。新增状态时要查 API 和数据库映射。record 自动生成组件访问器，如 `response.id()`，以及按组件工作的 `equals`、`hashCode` 和 `toString`。组件引用不可重新赋值，组件对象仍可能可变。sealed 把可直接实现或继承的类型限定在一组声明里，类似 TS 用判别联合限制分支。子类型可继续 `sealed`、关闭继承（如 `final` 或隐式 final 的 record），或显式 `non-sealed` 放开。

这几种声明各表达一种约束。`StatusCode` 适合有限状态，且 `SUCCEEDED.name()` 和示例的 `SUCCEEDED.code()` 是两个不同字符串，接口和数据库要确认使用哪个。record 适合把固定字段一起传递，例子中的紧凑构造器会在对象创建时校验字段。sealed 适合固定结果类型，便于 `switch` 逐一处理成功、失败等情况。

### 嵌套类型和初始化

```java
class Outer {
    private static int nextId;
    private int id;

    static { nextId = 100; } // 类初始化块
    { id = ++nextId; }      // 实例初始化块，在构造器主体前执行

    static class Nested {}  // new Outer.Nested()
    class Inner {           // outer.new Inner()
        int ownerId() { return Outer.this.id; }
    }

    Runnable action() {
        final String label = "task";
        class Local { String name() { return label; } } // 局部类
        return new Runnable() {                         // 匿名类
            @Override public void run() {
                System.out.println(new Local().name());
            }
        };
    }
}
```

匿名类中的 `this` 是这个匿名对象，Lambda 中的 `this` 沿用外层。两者捕获局部变量时，变量必须是 `final` 或实际没有重赋值。默认方法冲突可在重写中用 `某接口.super.method()` 明确选择直接父接口的实现。

## 泛型与集合

```java
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// 放进 main
List<String> ids = new ArrayList<>();
ids.add("task-1");
ids.add("task-2");
ids.add("task-1");
System.out.println(ids.get(0)); // task-1

Set<String> unique = new LinkedHashSet<>(ids);
System.out.println(unique);     // [task-1, task-2]

Map<String, String> statusById = new LinkedHashMap<>();
statusById.put("task-1", "PENDING");
statusById.put("task-1", "SUCCEEDED");
for (Map.Entry<String, String> entry : statusById.entrySet()) {
    System.out.println(entry.getKey() + ": " + entry.getValue()); // task-1: SUCCEEDED
}
```

Java 的 `List<T>`、`Set<T>`、`Map<K,V>` 对应 TS 常见的 `T[]`、`Set<T>` 和 `Map<K,V>`。HashMap 不保证遍历顺序，LinkedHashMap 可以保留插入顺序。自定义哈希键要让 `equals` 和 `hashCode` 一致，并避免依赖会变化的字段。`List.of(...)` 返回不可修改列表，`new ArrayList<>(source)` 得到可修改的浅拷贝，类似 JS 复制数组时仍共享内部对象。

```java
import java.util.List;

// 放进类体
static <T> T first(List<T> items) { return items.get(0); }

static <T extends Comparable<? super T>> T larger(T left, T right) {
    return left.compareTo(right) >= 0 ? left : right;
}

static double total(List<? extends Number> input) {
    double sum = 0;
    for (Number n : input) sum += n.doubleValue();
    return sum;
}

static void addDefault(List<? super Integer> output) {
    output.add(0);
}

static <T extends Number & Comparable<T>> T identity(T value) { return value; }

static class Box<T> {
    private final T value;
    Box(T value) { this.value = value; }
    T get() { return value; }
}
```

| 写法 | 含义 |
| --- | --- |
| `new Box<>("task-1")`、`Main.<String>first(ids)` | `<>` 让编译器推断类型参数，也可像 TS 一样显式给出，Java 显式实参写在方法名前。 |
| `List<?>`、`List<? extends Number>` | 元素的具体类型未知，或未知但上界是 Number。后一种读取可作 Number，通常不能添加具体值。 |
| `List<? super Integer>` | 可写入 Integer，读取时静态类型是 Object。 |
| `<T extends Number & Comparable<T>>` | 多个上界用 `&`。如果有类上界，类须放第一位。 |
| `List<Integer>`、裸 `List` | 泛型类型参数要用引用类型。裸类型会绕过一部分编译检查。Java 类型擦除通常不保留具体运行时类型实参，不能写 `new T()` 或 `instanceof List<String>` 来检查元素类型。 |

用两个方法区分通配符的方向。`total` 只需要从列表读取 Number，所以 `List<Integer>` 和 `List<Double>` 都能传入。`addDefault` 要写入 Integer，所以 `List<Integer>`、`List<Number>` 和 `List<Object>` 都能接收它写入的 `0`。这里的 `extends` 和 `super` 约束元素类型。列表能否修改，还取决于具体实现。例如传入 `List.of(1)` 仍会在执行 `add` 时抛异常。

Java 的泛型通常不变。`List<Integer>` 不能直接作为 `List<Number>`，因为后者允许写入 Double。泛型参数的嵌套类型可以写作 `Map<String, List<Integer>>`。

## Lambda 与 Stream

```java
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.function.Supplier;

// 放进 main
Predicate<String> isTask = id -> id.startsWith("task-");
Function<String, String> cleanup = (String id) -> {
    String result = id.trim();
    return result;
};
Function<String, String> trim = String::trim;           // 某类型的实例方法
Function<Integer, String> format = String::valueOf;    // 静态方法
String prefix = "task-";
Predicate<String> samePrefix = prefix::equals;          // 已有对象的实例方法
Supplier<List<String>> newList = ArrayList::new;         // 构造器
IntFunction<String[]> newArray = String[]::new;           // 数组构造器
```

Lambda 通过目标函数式接口确定参数和返回类型。`Predicate<T>` 返回布尔值，`Function<T,R>` 转换结果，`Supplier<T>` 没有输入，`Consumer<T>` 无返回值。TS 箭头函数的声明和块体形式类似。Java 11 起还可以统一写 `(var a, var b) -> ...`。Java 的 `@FunctionalInterface` 可让编译器检查接口是否符合函数式接口条件。

```java
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

// 放进 main
List<String> raw = Arrays.asList(" task-1 ", "", " task-2 ", " task-1 ");
List<String> ids = raw.stream()
    .map(String::trim)
    .filter(id -> id.startsWith("task-"))
    .distinct()
    .collect(Collectors.toList());
System.out.println(ids); // [task-1, task-2]
```

```typescript
const raw = [" task-1 ", "", " task-2 ", " task-1 "];
const ids = [...new Set(raw.map(id => id.trim()).filter(id => id.startsWith("task-")))];
console.log(ids); // ["task-1", "task-2"]
```

可以拿第一项 `" task-1 "` 跟一遍数据。`map` 去掉空格，`filter` 按前缀保留它，`distinct` 根据元素相等性去重，最后收集成列表。顺序流里，一个元素会沿这些操作一路处理，通常不会为每个中间操作都建一份列表。如果把 `distinct()` 后的结果先存为 `Stream<String>`，直到调用 `collect` 等终止操作，才会开始遍历元素。

JS 数组方法立即计算。Java Stream 通常在 `collect`、`toList`、`reduce` 等终止操作触发时处理，并且一个流只能消费一次。`Stream.toList()`（Java 16+）返回不可修改列表。把 List 转 Map 时，双参数 `Collectors.toMap` 遇到重复键会抛异常。需要后值覆盖前值时显式传合并规则 `(oldValue, newValue) -> newValue`。

## 异常与资源

```java
static int parseRetries(String text) {
    try {
        int n = Integer.parseInt(text);
        if (n < 0) throw new IllegalArgumentException("次数必须非负");
        return n;
    } catch (NumberFormatException cause) {
        throw new IllegalArgumentException("次数必须是整数", cause);
    } finally {
        // 正常返回或抛出异常后通常都会执行这里。
    }
}
```

`parseRetries("abc")` 在解析时抛 `NumberFormatException`，进入 `catch`，再用更贴近业务的消息向上传播。原异常作为 `cause` 保留下来，方便从异常链定位原因。`parseRetries("-1")` 可以解析成整数，但未通过业务条件，直接抛出“次数必须非负”。这个例子把格式错误和业务规则错误分开处理。

`throw` 抛出异常对象。`throws` 声明方法可能向上抛出的异常。对 `IOException` 等受检异常，调用方通常需要捕获或声明。对 `RuntimeException` 和 `Error` 没有这项编译要求。TS 有 `try/catch/finally`，但异常声明不受同样的编译检查。

```java
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Optional;

// 放进类体
static Optional<String> readFirstLine(Path path) throws IOException {
    try (BufferedReader reader = Files.newBufferedReader(path)) {
        return Optional.ofNullable(reader.readLine());
    } catch (NoSuchFileException | AccessDeniedException cause) {
        throw new IOException("无法读取文件", cause);
    }
}
```

`try (...)` 会按反向顺序关闭资源。Java 9 起可把已声明的 final 或实际未重赋值的资源变量直接写成 `try (reader)`。多个异常类型共用处理逻辑时可用 `catch (A | B e)`。常见的自定义异常声明是 `class TaskMissing extends RuntimeException { TaskMissing(String id) { super(id); } }`。

```java
java.util.Optional<String> finishedAt = java.util.Optional.ofNullable(null);
String label = finishedAt.map(time -> "完成于 " + time).orElse("尚未完成");
System.out.println(label); // 尚未完成
```

TS 用 `T | undefined` 表达缺失，并可用 `??` 提供默认值。Java 可用 Optional 的 `map`、`orElse`、`orElseGet` 或 `orElseThrow`。需要延迟计算默认值时用 `orElseGet`。读取空引用的成员或拆箱空包装值会抛空指针异常。看接口时要区分空值、无记录和数据库失败。

## 注解包模块与少见语法

### 注解的声明和用法

```java
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE_USE})
@interface Tag {
    String value();
    int level() default 1;
}

class TaggedTask {
    @Deprecated
    void oldMethod() {}                      // 无参数注解

    @Tag("handler")
    void handle(List<@Tag("id") String> ids) {} // 单值简写和类型位置

    @Tag(value = "validate", level = 2)
    void validate() {}                       // 具名参数
}
```

`@Override` 提供编译检查，`@SuppressWarnings("unchecked")` 抑制指定警告，`@SafeVarargs` 声明符合条件的泛型可变参数方法或构造器不会以不安全方式使用数组。`@Repeatable` 可配合容器注解允许重复标注。`@Target` 限定标注位置，`@Retention` 决定保留到源码、class 文件还是运行时。它们可和 TS 装饰器作表面类比。Java 注解提供元数据，具体行为来自编译器、框架或其他读取者。

读框架里的注解时，可以看谁消费它。示例里的 `@Tag` 只是记录标签，声明为 `RUNTIME` 后运行时工具才有机会通过反射读取。后文的 `@GetMapping` 会影响路由，是因为 Spring 在注册控制器时识别它并建立映射。

### package、import 和模块

```java
package demo.task;

import java.util.List;                   // 导入一个类型
import java.time.*;                       // 按需导入类型，不含子包
import static java.lang.Math.max;         // 导入一个静态成员
import static java.util.Objects.*;        // 按需导入静态成员

class Limits {
    List<String> tags = requireNonNull(List.of("task"));
    int limit = max(1, 5);
}
```

`package` 声明命名空间，`import` 让源码可以写短名字。它们和 JS 的模块导入长得相似，但 Java 的类型导入不会执行被导入类的代码。包注解通常写在 `package-info.java` 的 package 声明前。

```java
// module-info.java，Java 9+。下列 demo 类型和包需在同一个示例项目中存在。
module demo.tasks {
    requires java.logging;
    requires transitive java.sql;            // 使用本模块者也能读该依赖
    requires static java.compiler;           // 编译期必需，运行期可选
    exports demo.task.api;
    exports demo.task.internal to demo.app;  // 仅向指定模块导出
    opens demo.task.dto;                     // 允许反射访问
    opens demo.task.model to demo.app;
    uses demo.task.api.Runner;
    provides demo.task.api.Runner with demo.task.impl.LocalRunner;
}
```

`open module` 可以把整个模块的包开放给深度反射，这时不再写单独的 `opens` 指令。`exports` 和 `opens` 分别管常规访问与反射访问。Maven／Gradle 里的项目模块说的是构建组织，也可能与 Java 模块同时存在。

### 少见修饰符与特殊写法

```java
class LegacyTask {
    private volatile boolean cancelled; // 可见性与有序性保证，不使 count++ 原子化
    private transient String localCache; // Java 默认对象序列化会跳过
    private int count;

    synchronized void increment() { count++; }  // 锁当前实例
    void clear() {
        synchronized (this) { count = 0; }      // 同一个监视器
    }

    native int platformStatus();      // 无 Java 方法体，由本地实现提供
    strictfp double ratio() { return 1.0 / 3; } // Java 17 起浮点始终严格
    void inspect(LegacyTask this) {}   // 显式接收者参数，可用于给 this 的类型加注解
}
```

| 少见写法 | 怎么读 |
| --- | --- |
| `int a = 0, b = 1;`、`int a[];` | 同一声明可有多个变量。数组维度也可写在变量名后，日常更常写 `int[] a`。 |
| `(Runnable & java.io.Serializable) () -> {}` | 交叉类型强制转换。这个 Lambda 同时实现两个接口。 |
| `super::method`、`Outer.this`、`new Outer().new Inner()` | 分别指定父类方法、外层实例、绑定外层实例创建内部类。内部类继承还可以见到 `outer.super(...)`。 |
| `enum Operation { ADD { ... }, SUBTRACT { ... }; ... }` | 枚举常量可以有自己的类体，通常用来重写枚举的方法。 |
| `interface Child extends Left, Right {}`、`interface X { int SIZE = 3; }` | 接口可继承多个接口，接口字段隐式是 `public static final`。 |
| `record Task(String... tags) {}` | record 最后一个组件可变长，组件类型为数组。数组内容仍可修改。 |
| `(final int a, final int b) -> a + b` | Lambda 参数可显式标类型和 `final`。在同组参数内统一采用声明形式。 |
| `goto`、`const`、`_` | `goto` 和 `const` 是保留词但无对应语句。`_` 从 Java 9 起不能当普通标识符，Java 22 起在特定位置表示不命名。 |

## 版本速查

| 正式版本 | 读代码时常见的变化 |
| --- | --- |
| Java 5／7／8 | 泛型、注解、枚举、增强 for、可变参数和静态导入。后来加入菱形语法、多异常捕获和资源管理，再加入 Lambda、方法引用和接口默认方法。 |
| Java 9–11 | 模块、接口私有方法、引用已有变量的资源块。Java 10 加局部 `var`，Java 11 支持 Lambda 参数写 `var)。 |
| Java 14–17 | switch 表达式（14）、文本块（15）、record 和 `instanceof` 类型模式（16）、sealed 类型（17）。 |
| Java 21 | record 模式、模式 switch、`when` 守卫和 `case null` 正式可用。 |
| Java 22 | 部分变量声明和模式可用 `_` 省去名字。 |
| Java 25 | 模块导入、紧凑源文件和实例 `main`、灵活构造器体正式可用。 |
| Java 26–27 | 本手册区分正式语法和预览。基本类型模式及相关 `instanceof`、`switch` 扩展仍是预览，Java 27 为第五次预览。 |

[Oracle 各版本语言变化表](https://docs.oracle.com/en/java/javase/27/language/java-language-changes-summary.html)

### Java 22+ 的不命名变量和模式

```java
record Event(String id, int attempts) {}

Object input = new Event("task-1", 2);
if (input instanceof Event(String id, _)) {
    System.out.println(id);
}

try {
    Integer.parseInt("invalid");
} catch (NumberFormatException _) {
    System.out.println("格式错误");
}
```

`_` 可用于部分局部变量、循环变量、资源变量、catch 或 Lambda 参数，也可用于 record 解构中的不命名模式。它不会创建可读取的名字。

### Java 25 的三类新写法

```java
// 模块导入（可在普通源文件中使用）
import module java.base;

class Tasks {
    List<String> ids = List.of("task-1");
}
```

```java
// Hello.java，紧凑源文件，运行 java Hello.java
void main() {
    IO.println("Hello, Java");
}
```

```java
// 灵活构造器体，在调用 super(...) 前验证参数
class Parent {
    Parent(int count) {}
}
class Child extends Parent {
    Child(int count) {
        if (count < 0) throw new IllegalArgumentException("count");
        super(count);
    }
}
```

在 Java 21，显式的 `super(...)` 或 `this(...)` 要在构造器体开头。Java 25 允许在构造器开头执行部分语句。上例只读取构造器参数。[Oracle 灵活构造器体说明](https://docs.oracle.com/en/java/javase/27/language/flexible-constructor-bodies.html)

### 预览和已撤回的写法

```java
// Java 27 Preview，value 可精确转换成 int 时匹配
long value = 42L;
if (value instanceof int small) {
    System.out.println(small);
}
```

遇到“本地能跑、CI 编译失败”时，先对照实际运行的 JDK 与项目的编译目标。`java -version` 说明当前启动器的版本，Maven 或 Gradle 可能另选工具链，编译也可能通过 `--release` 锁定目标。比如本机用 JDK 21，项目指定 Java 17，Java 21 正式可用的模式 switch 仍会被编译器拒绝。

预览语法需要相同版本的 JDK，例如 `javac --enable-preview --release 27 Main.java` 和 `java --enable-preview Main`。历史代码里的 `STR."..."` 是 Java 21／22 预览过的字符串模板，Java 23 已撤回。[Oracle 预览功能说明](https://docs.oracle.com/en/java/javase/27/language/preview-language-vm-features.html) · [Oracle 语言变化表](https://docs.oracle.com/en/java/javase/27/language/java-language-changes-summary.html)

需要确定某种组合是否合法时，查 Java 语言规范的完整语法产生式。[Java 21 JLS 第 19 章](https://docs.oracle.com/javase/specs/jls/se21/html/jls-19.html) · [Java 27 JLS](https://docs.oracle.com/javase/27/docs/specs/jls/index.html)

## 标准库与后端阅读

### 常用类库速查

```java
import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;

// 放进 main
Instant time = Instant.parse("2026-11-25T18:00:00Z");
System.out.println(time.atZone(ZoneId.of("Asia/Shanghai")).toLocalDate()); // 2026-11-26

BigDecimal price = new BigDecimal("0.10");
System.out.println(price.multiply(BigDecimal.valueOf(3))); // 0.30
```

| 看见这些 API | 先确认 |
| --- | --- |
| `Instant`、`LocalDate`、`LocalDateTime` | 传的是时间点、日期，还是无时区的本地日期时间。和前端统一时区与序列化格式。 |
| `BigDecimal`、`Math.multiplyExact` | 查精度、舍入、溢出。BigDecimal 用 `compareTo` 看数值，用 `equals` 还会比较标度。 |
| `Path`、`Files`、`AutoCloseable` | 查路径来源、字符编码和资源关闭方式。 |
| `Thread`、`ExecutorService`、`CompletableFuture` | 查线程、超时、异常和共享状态。可以把部分 Future 的组合写法与 Promise 对照。 |

### 把语法串到真实请求

假设这个路由已要求登录，Spring 项目已有 `TaskService` 和响应 DTO。以下是控制器片段。

```java
@RestController
@RequestMapping("/api/tasks")
class TaskController {
    private final TaskService tasks;

    TaskController(TaskService tasks) {
        this.tasks = tasks;
    }

    @GetMapping("/{id}")
    TaskResponse get(@PathVariable("id") String id, Principal caller) {
        return tasks.getOwnedTask(id, caller.getName());
    }
}
```

把这段代码当作一次具体请求来看。`GET /api/tasks/task-1` 的最后一段绑定到 `id`，`caller` 来自请求的认证上下文。构造器参数 `TaskService` 显示控制器依赖哪个服务，方法返回值 `TaskResponse` 指向客户端会拿到的数据形状。沿着这几个类型和方法跳转，就能把注解、普通方法调用和接口契约串起来。

1. 从前端 Network 记录 method、URL、输入和状态。看 Controller 怎样用 `@PathVariable`、`@RequestParam`、`@RequestBody` 绑定参数，项目在哪里做入口校验和鉴权。
2. 追 Service 的注入和实际实现。对照调用者，查筛选条件、事务和异常映射，确认登录身份用于资源归属检查。对数据库写入查涉及的表、边界和失败后的持久化结果。
3. 追 DTO 与前端类型。例如 `finishedAt?: string` 和 `finishedAt: string | null` 表达不同契约。验证已有、历史和未完成任务，以及其他用户访问时的项目约定。涉及 SQL 或事务时用集成测试验证，Mock 适合隔离业务规则。

JUnit 5 的单元测试片段，假设能调用本手册中的金额方法。

```java
@Test
void calculatesTotalAndRejectsNegativeQuantity() {
    assertEquals(375L, totalInCents(125, 3));
    assertThrows(IllegalArgumentException.class, () -> totalInCents(125, -1));
}
```

**练习**。挑一个 AI 改动，列出涉及的调用方、字段、数据表与失败路径。分别用正常、边界和失败场景验证，再记录证据与仍未确认的假设。[AI 代码审查清单](../03-AI代码审查清单.md) · [返回学习计划](../README.md)
