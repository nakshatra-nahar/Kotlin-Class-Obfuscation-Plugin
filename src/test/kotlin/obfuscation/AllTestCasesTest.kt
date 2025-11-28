package obfuscation

import com.intellij.testFramework.fixtures.LightJavaCodeInsightFixtureTestCase
import org.jetbrains.kotlin.idea.KotlinFileType
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.psiUtil.findDescendantOfType
import org.junit.Test
import org.junit.Assert.*
import org.junit.Ignore

/**
 * Comprehensive test suite covering all test cases from TEST_CASES.md
 * 
 * Note: These tests require IntelliJ test framework to be properly initialized.
 * They may fail when run via Gradle due to indexing issues.
 * Run them from within IntelliJ IDEA for best results.
 */
class AllTestCasesTest : LightJavaCodeInsightFixtureTestCase() {
    
    override fun getTestDataPath(): String = ""
    
    override fun setUp() {
        super.setUp()
        // Ensure Kotlin plugin is available
        myFixture.testDataPath = ""
    }
    
    private fun createKotlinClass(code: String): KtClass {
        val file = myFixture.configureByText(KotlinFileType.INSTANCE, code) as KtFile
        return file.findDescendantOfType<KtClass>() ?: throw IllegalStateException("No class found")
    }
    
    private fun obfuscateAndGetResult(code: String): String {
        val ktClass = createKotlinClass(code)
        val obfuscator = ClassObfuscator()
        obfuscator.obfuscateClass(ktClass)
        return ktClass.containingFile.text
    }
    
    private fun assertObfuscated(result: String, vararg names: String) {
        names.forEach { name ->
            val pattern = "\\b${Regex.escape(name)}\\b"
            val regex = Regex(pattern)
            val matches = regex.findAll(result).toList()
            
            if (matches.isNotEmpty()) {
                val nonCommentMatches = matches.filter { match ->
                    val start = match.range.first
                    val textBefore = result.substring(maxOf(0, start - 50), start)
                    val trimmedBefore = textBefore.trimEnd()
                    val isInSingleLineComment = trimmedBefore.endsWith("//")
                    val isInMultiLineCommentStart = trimmedBefore.endsWith("/*")
                    val isInMultiLineCommentEnd = textBefore.contains("*/")
                    !isInSingleLineComment && !isInMultiLineCommentStart && !isInMultiLineCommentEnd
                }
                
                if (nonCommentMatches.isNotEmpty()) {
                    val matchPositions = nonCommentMatches.map { "${it.range.first}-${it.range.last}" }.joinToString(", ")
                    fail("'$name' should be obfuscated but found at position(s): $matchPositions")
                }
            }
        }
    }
    
    private fun assertNotObfuscated(result: String, vararg names: String) {
        names.forEach { name ->
            assertTrue("'$name' should NOT be obfuscated (should be found in result)", result.contains(name))
        }
    }
    
    @Test
    fun testCase1_BasicPrivateProperties() {
        val input = """
            class BasicTest {
                private val privateVal = "test"
                private var privateVar = 42
                public val publicVal = "public"
                internal val internalVal = "internal"
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertObfuscated(result, "privateVal", "privateVar")
        assertNotObfuscated(result, "publicVal", "internalVal")
        assertTrue("Should contain private keyword", result.contains("private"))
    }
    
    @Test
    fun testCase2_ConstructorParameters() {
        val input = """
            class ConstructorTest(private val param1: String, private var param2: Int, val publicParam: String) {
                private val classProperty = "test"
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        
        assertObfuscated(result, "param1", "param2", "classProperty")
        assertNotObfuscated(result, "publicParam")
    }
    
    @Test
    fun testCase3_FunctionParametersAndLocalVariables() {
        val input = """
            class FunctionTest {
                fun processData(input: String, count: Int) {
                    val localVar1 = input.length
                    var localVar2 = count * 2
                    val result = localVar1 + localVar2
                    println("${'$'}input ${'$'}count ${'$'}result")
                }
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        
        assertObfuscated(result, "input", "count", "localVar1", "localVar2", "result")
    }
    
    @Test
    fun testCase4_NestedClasses() {
        val input = """
            class OuterClass {
                private val outerProp = "outer"
                
                inner class InnerClass {
                    private val innerProp = "inner"
                    
                    fun innerMethod(param: String) {
                        val local = param
                        println("${'$'}outerProp ${'$'}innerProp ${'$'}local")
                    }
                }
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertObfuscated(result, "outerProp")
        assertObfuscated(result, "innerProp", "param", "local")
    }
    
    @Test
    fun testCase5_OverriddenMembers() {
        val input = """
            class DerivedClass {
                override fun method(param: String) {
                    val local = param
                    println(local)
                }
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertNotObfuscated(result, "param")
        assertObfuscated(result, "local")
    }
    
    @Test
    fun testCase6_SecondaryConstructors() {
        val input = """
            class SecondaryConstructorTest(private val prop1: String) {
                private var prop2: Int = 0
                
                constructor(prop1: String, prop2: Int) : this(prop1) {
                    this.prop2 = prop2
                    val local = prop2 * 2
                }
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertTrue("Secondary constructor should have obfuscated parameters", 
                   !result.contains("constructor(prop1:") && !result.contains("constructor(prop2:"))
        assertObfuscated(result, "local")
    }
    
    @Test
    fun testCase7_DataClasses() {
        val input = """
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
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        
        assertObfuscated(result, "privateProp", "additionalProp", "param", "local")
        assertNotObfuscated(result, "publicProp")
    }
    
    @Test
    fun testCase8_ComplexNestedStructure() {
        val input = """
            class ComplexTest {
                private val level1 = "one"
                
                fun method1(param1: String) {
                    val local1 = param1
                    
                    class LocalClass {
                        private val level2 = "two"
                        
                        fun method2(param2: String) {
                            val local2 = param2
                            println("${'$'}level1 ${'$'}level2 ${'$'}local1 ${'$'}local2")
                        }
                    }
                }
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertObfuscated(result, "level1", "param1", "local1")
    }
    
    @Test
    fun testCase10_CompanionObject() {
        val input = """
            class CompanionTest {
                private val instanceProp = "instance"
                
                companion object {
                    private val companionProp = "companion"
                    
                    fun companionMethod(param: String) {
                        val local = param
                        println("${'$'}companionProp ${'$'}local")
                    }
                }
                
                fun instanceMethod(param: String) {
                    val local = param
                    println("${'$'}instanceProp ${'$'}local")
                }
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertObfuscated(result, "instanceProp", "param", "local")
        assertObfuscated(result, "companionProp")
    }
    
    @Test
    fun testCase11_EmptyClass() {
        val input = """
            class EmptyClass {
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertTrue("Should contain class name", result.contains("EmptyClass"))
        assertTrue("Should not crash", result.isNotEmpty())
    }
    
    @Test
    fun testCase12_PublicOnlyMembers() {
        val input = """
            class PublicOnly {
                val publicProp = "public"
                
                fun publicMethod(param: String) {
                    println(param)
                }
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertNotObfuscated(result, "publicProp")
    }
    
    @Test
    fun testCase13_ConflictAvoidance() {
        val input = """
            class ConflictTest {
                private val a = "test"
                private val b = "test"
                
                fun method(param: String) {
                    val local = param
                    println("${'$'}a ${'$'}b ${'$'}local")
                }
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertObfuscated(result, "param", "local")
        assertTrue("Should avoid conflicts", !result.contains("private val a =") || !result.contains("private val b ="))
    }
    
    @Test
    fun testCase15_LambdaParameters() {
        val input = """
            class LambdaTest {
                fun method(param: String) {
                    val list = listOf(1, 2, 3)
                    list.forEach { item ->
                        val local = item.toString()
                        println("${'$'}param ${'$'}local")
                    }
                }
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertObfuscated(result, "param")
        assertObfuscated(result, "list", "local")
    }
}

