# Test Cases for Kotlin Class Obfuscation Plugin

## Test Case 1: Basic Private Properties

**Input:**
```kotlin
class BasicTest {
    private val privateVal = "test"
    private var privateVar = 42
    public val publicVal = "public"
    internal val internalVal = "internal"
}
```

**Expected Output:**
```kotlin
class BasicTest {
    private val a = "test"
    private var b = 42
    public val publicVal = "public"  // NOT obfuscated
    internal val internalVal = "internal"  // NOT obfuscated
}
```

**What to verify:**
- ✅ Private properties are obfuscated
- ✅ Public/internal properties are NOT obfuscated

---

## Test Case 2: Constructor Parameters

**Input:**
```kotlin
class ConstructorTest(private val param1: String, private var param2: Int, val publicParam: String) {
    private val classProperty = "test"
}
```

**Expected Output:**
```kotlin
class ConstructorTest(private val a: String, private var b: Int, val publicParam: String) {
    private val c = "test"
}
```

**What to verify:**
- ✅ Private constructor parameters (val/var) are obfuscated
- ✅ Public constructor parameters are NOT obfuscated
- ✅ Regular constructor parameters (not val/var) are NOT obfuscated

---

## Test Case 3: Function Parameters and Local Variables

**Input:**
```kotlin
class FunctionTest {
    fun processData(input: String, count: Int) {
        val localVar1 = input.length
        var localVar2 = count * 2
        val result = localVar1 + localVar2
        println("$input $count $result")
    }
}
```

**Expected Output:**
```kotlin
class FunctionTest {
    fun processData(a: String, b: Int) {
        val c = a.length
        var d = b * 2
        val e = c + d
        println("$a $b $e")
    }
}
```

**What to verify:**
- ✅ Function parameters are obfuscated
- ✅ Local variables (val and var) are obfuscated
- ✅ All references are updated correctly

---

## Test Case 4: Nested Classes

**Input:**
```kotlin
class OuterClass {
    private val outerProp = "outer"
    
    inner class InnerClass {
        private val innerProp = "inner"
        
        fun innerMethod(param: String) {
            val local = param
            println("$outerProp $innerProp $local")
        }
    }
}
```

**Expected Output:**
```kotlin
class OuterClass {
    private val a = "outer"
    
    inner class InnerClass {
        private val a = "inner"  // Separate sequence starts
        
        fun innerMethod(a: String) {
            val b = a
            println("$a $a $b")  // Note: outerProp reference should work
        }
    }
}
```

**What to verify:**
- ✅ Each nested class gets its own naming sequence
- ✅ Outer class properties are accessible from inner class
- ✅ Inner class elements are obfuscated independently

---

## Test Case 5: Overridden Members (Should NOT be obfuscated)

**Input:**
```kotlin
open class BaseClass {
    open fun method(param: String) {
        println(param)
    }
}

class DerivedClass : BaseClass() {
    override fun method(param: String) {
        val local = param
        super.method(local)
    }
}
```

**Expected Output:**
```kotlin
open class BaseClass {
    open fun method(param: String) {
        println(param)
    }
}

class DerivedClass : BaseClass() {
    override fun method(param: String) {  // param NOT obfuscated
        val a = param
        super.method(a)
    }
}
```

**What to verify:**
- ✅ Overridden function parameters are NOT obfuscated
- ✅ Local variables in overridden methods ARE obfuscated

---

## Test Case 6: Secondary Constructors

**Input:**
```kotlin
class SecondaryConstructorTest(private val prop1: String) {
    private var prop2: Int = 0
    
    constructor(prop1: String, prop2: Int) : this(prop1) {
        this.prop2 = prop2
        val local = prop2 * 2
    }
}
```

**Expected Output:**
```kotlin
class SecondaryConstructorTest(private val a: String) {
    private var b: Int = 0
    
    constructor(a: String, b: Int) : this(a) {
        this.b = b
        val c = b * 2
    }
}
```

**What to verify:**
- ✅ Secondary constructor parameters are obfuscated
- ✅ Local variables in constructor are obfuscated

---

## Test Case 7: Data Classes

**Input:**
```kotlin
data class DataClassTest(
    private val privateProp: String,
    val publicProp: Int
) {
    private val additionalProp = "test"
    
    fun process(param: String) {
        val local = param + privateProp
        println(local)
    }
}
```

**Expected Output:**
```kotlin
data class DataClassTest(
    private val a: String,
    val publicProp: Int
) {
    private val b = "test"
    
    fun process(a: String) {
        val b = a + a  // Note: references to privateProp should work
        println(b)
    }
}
```

**What to verify:**
- ✅ Private properties in data class are obfuscated
- ✅ Public properties are NOT obfuscated
- ✅ Component functions still work (if applicable)

---

## Test Case 8: Complex Nested Structure

**Input:**
```kotlin
class ComplexTest {
    private val level1 = "one"
    
    fun method1(param1: String) {
        val local1 = param1
        
        class LocalClass {
            private val level2 = "two"
            
            fun method2(param2: String) {
                val local2 = param2
                println("$level1 $level2 $local1 $local2")
            }
        }
    }
}
```

**Expected Output:**
```kotlin
class ComplexTest {
    private val a = "one"
    
    fun method1(a: String) {
        val b = a
        
        class LocalClass {
            private val a = "two"  // New sequence
            
            fun method2(a: String) {
                val b = a
                println("$a $a $b $b")  // References should work
            }
        }
    }
}
```

**What to verify:**
- ✅ Local classes get separate scopes
- ✅ Outer scope variables are accessible

---

## Test Case 9: Multiple Functions

**Input:**
```kotlin
class MultipleFunctions {
    private val shared = "shared"
    
    fun function1(param1: String) {
        val local1 = param1
        println("$shared $local1")
    }
    
    fun function2(param2: Int) {
        val local2 = param2
        println("$shared $local2")
    }
}
```

**Expected Output:**
```kotlin
class MultipleFunctions {
    private val a = "shared"
    
    fun function1(a: String) {
        val b = a
        println("$a $b")
    }
    
    fun function2(a: Int) {
        val b = a
        println("$a $b")
    }
}
```

**What to verify:**
- ✅ Each function's parameters get obfuscated
- ✅ Shared class properties are accessible from all functions

---

## Test Case 10: Companion Object

**Input:**
```kotlin
class CompanionTest {
    private val instanceProp = "instance"
    
    companion object {
        private val companionProp = "companion"
        
        fun companionMethod(param: String) {
            val local = param
            println("$companionProp $local")
        }
    }
    
    fun instanceMethod(param: String) {
        val local = param
        println("$instanceProp $local")
    }
}
```

**Expected Output:**
```kotlin
class CompanionTest {
    private val a = "instance"
    
    companion object {
        private val a = "companion"  // Separate sequence
        
        fun companionMethod(a: String) {
            val b = a
            println("$a $b")
        }
    }
    
    fun instanceMethod(a: String) {
        val b = a
        println("$a $b")
    }
}
```

**What to verify:**
- ✅ Companion object gets separate scope
- ✅ Companion object members are obfuscated

---

## Test Case 11: Edge Case - Empty Class

**Input:**
```kotlin
class EmptyClass {
}
```

**Expected Output:**
```kotlin
class EmptyClass {
}
```

**What to verify:**
- ✅ No errors with empty class
- ✅ Plugin handles gracefully

---

## Test Case 12: Edge Case - Only Public Members

**Input:**
```kotlin
class PublicOnly {
    val publicProp = "public"
    
    fun publicMethod(param: String) {
        println(param)
    }
}
```

**Expected Output:**
```kotlin
class PublicOnly {
    val publicProp = "public"  // NOT obfuscated
    
    fun publicMethod(param: String) {  // param NOT obfuscated (public function)
        println(param)
    }
}
```

**What to verify:**
- ✅ Public members are NOT obfuscated
- ✅ Function parameters in public functions are NOT obfuscated (if that's the behavior)

---

## Test Case 13: Conflict Avoidance

**Input:**
```kotlin
class ConflictTest {
    private val a = "test"  // Already uses 'a'
    private val b = "test"
    
    fun method(param: String) {
        val local = param
        println("$a $b $local")
    }
}
```

**Expected Output:**
```kotlin
class ConflictTest {
    private val a = "test"  // Existing identifier
    private val b = "test"  // Existing identifier
    
    fun method(a: String) {  // Should skip 'a' and 'b', use 'c'?
        val b = a  // Should skip 'a' and 'b', use 'c'?
        println("$a $b $b")
    }
}
```

**What to verify:**
- ✅ Plugin avoids conflicts with existing identifiers
- ✅ Generates safe replacement names

---

## Test Case 14: String Templates

**Input:**
```kotlin
class StringTemplateTest {
    private val prop = "value"
    
    fun method(param: String) {
        val local = "local"
        val result = "$prop $param $local ${prop.length}"
        println(result)
    }
}
```

**Expected Output:**
```kotlin
class StringTemplateTest {
    private val a = "value"
    
    fun method(a: String) {
        val b = "local"
        val c = "$a $a $b ${a.length}"
        println(c)
    }
}
```

**What to verify:**
- ✅ References in string templates are updated
- ✅ Complex string template expressions work

---

## Test Case 15: Lambda Parameters

**Input:**
```kotlin
class LambdaTest {
    fun method(param: String) {
        val list = listOf(1, 2, 3)
        list.forEach { item ->
            val local = item.toString()
            println("$param $local")
        }
    }
}
```

**Expected Output:**
```kotlin
class LambdaTest {
    fun method(a: String) {
        val b = listOf(1, 2, 3)
        b.forEach { a ->  // Lambda parameter obfuscated?
            val b = a.toString()
            println("$a $b")
        }
    }
}
```

**What to verify:**
- ✅ Lambda parameters are handled (if they should be obfuscated)
- ✅ Local variables in lambdas are obfuscated

---

## How to Test

1. Create a new Kotlin file in the sandbox IntelliJ instance
2. Copy each test case into the file
3. Place your cursor inside the class
4. Right-click → "Obfuscate Class"
5. Verify the output matches the expected result
6. Check that the code still compiles (Build → Rebuild Project)

## Notes

- Some test cases may reveal edge cases or limitations
- The actual output might differ slightly based on implementation details
- Focus on verifying that:
  - Private members are obfuscated
  - Public members are NOT obfuscated
  - Overridden members are NOT obfuscated
  - References are updated correctly
  - Code remains syntactically correct

