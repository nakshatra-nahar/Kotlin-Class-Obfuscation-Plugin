package obfuscation

import com.intellij.testFramework.fixtures.LightJavaCodeInsightFixtureTestCase
import org.jetbrains.kotlin.idea.KotlinFileType
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.psiUtil.findDescendantOfType
import org.junit.Test
import org.junit.Assert.*

/**
 * Integration tests for obfuscation using IntelliJ test framework.
 * These tests verify that obfuscation works correctly on various Kotlin class structures.
 * 
 * Note: These tests require IntelliJ test framework to be properly initialized.
 * Run them from within IntelliJ IDEA for best results.
 */
class ObfuscationIntegrationTest : LightJavaCodeInsightFixtureTestCase() {
    
    override fun getTestDataPath(): String = ""
    
    override fun setUp() {
        super.setUp()
        myFixture.testDataPath = ""
    }
    
    /**
     * Helper to create a Kotlin file and get the class
     */
    private fun createKotlinClass(code: String): KtClass {
        val file = myFixture.configureByText(KotlinFileType.INSTANCE, code) as KtFile
        return file.findDescendantOfType<KtClass>() ?: throw IllegalStateException("No class found in code")
    }
    
    /**
     * Helper to obfuscate and get result
     */
    private fun obfuscateAndGetResult(code: String): String {
        val ktClass = createKotlinClass(code)
        val obfuscator = ClassObfuscator()
        obfuscator.obfuscateClass(ktClass)
        return ktClass.containingFile.text
    }
    
    @Test
    fun testBasicPrivateProperties() {
        val input = """
            class BasicTest {
                private val privateVal = "test"
                private var privateVar = 42
                public val publicVal = "public"
                internal val internalVal = "internal"
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertTrue("privateVal should be obfuscated", !result.contains("privateVal"))
        assertTrue("privateVar should be obfuscated", !result.contains("privateVar"))
        assertTrue("publicVal should NOT be obfuscated", result.contains("publicVal"))
        assertTrue("internalVal should NOT be obfuscated", result.contains("internalVal"))
        assertTrue("Should have private properties", result.contains("private val") || result.contains("private var"))
    }
    
    @Test
    fun testConstructorParameters() {
        val input = """
            class ConstructorTest(private val param1: String, private var param2: Int, val publicParam: String) {
                private val classProperty = "test"
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertTrue("param1 should be obfuscated", !result.contains("param1"))
        assertTrue("param2 should be obfuscated", !result.contains("param2"))
        assertTrue("publicParam should NOT be obfuscated", result.contains("publicParam"))
        assertTrue("classProperty should be obfuscated", !result.contains("classProperty"))
    }
    
    @Test
    fun testFunctionParametersAndLocalVariables() {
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
        assertTrue("input parameter should be obfuscated", !result.contains("input:"))
        assertTrue("count parameter should be obfuscated", !result.contains("count:"))
        assertTrue("localVar1 should be obfuscated", !result.contains("localVar1"))
        assertTrue("localVar2 should be obfuscated", !result.contains("localVar2"))
        assertTrue("result should be obfuscated", !result.contains("result"))
    }
    
    @Test
    fun testSecondaryConstructors() {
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
        assertTrue("Secondary constructor prop1 should be obfuscated", 
                   !result.contains("constructor(prop1:") || result.contains("constructor(a:") || result.contains("constructor(b:"))
        assertTrue("Secondary constructor prop2 should be obfuscated",
                   !result.contains("constructor(") || !result.contains("prop2: Int"))
        assertTrue("local should be obfuscated", !result.contains("val local ="))
    }
    
    @Test
    fun testDataClasses() {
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
        assertTrue("privateProp should be obfuscated", !result.contains("privateProp"))
        assertTrue("additionalProp should be obfuscated", !result.contains("additionalProp"))
        assertTrue("publicProp should NOT be obfuscated", result.contains("publicProp"))
        assertTrue("param should be obfuscated", !result.contains("param:"))
        assertTrue("local should be obfuscated", !result.contains("val local ="))
    }
    
    @Test
    fun testMultipleFunctions() {
        val input = """
            class MultipleFunctions {
                private val shared = "shared"
                
                fun function1(param1: String) {
                    val local1 = param1
                    println("${'$'}shared ${'$'}local1")
                }
                
                fun function2(param2: Int) {
                    val local2 = param2
                    println("${'$'}shared ${'$'}local2")
                }
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertTrue("param1 should be obfuscated", !result.contains("param1:"))
        assertTrue("param2 should be obfuscated", !result.contains("param2:"))
        assertTrue("local1 should be obfuscated", !result.contains("local1"))
        assertTrue("local2 should be obfuscated", !result.contains("local2"))
        assertTrue("shared should be obfuscated", !result.contains("private val shared"))
    }
    
    @Test
    fun testEmptyClass() {
        val input = """
            class EmptyClass {
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertTrue("Empty class should remain unchanged", result.contains("class EmptyClass"))
    }
    
    @Test
    fun testPublicOnlyMembers() {
        val input = """
            class PublicOnly {
                val publicProp = "public"
                
                fun publicMethod(param: String) {
                    println(param)
                }
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertTrue("publicProp should NOT be obfuscated", result.contains("publicProp"))
    }
    
    @Test
    fun testStringTemplates() {
        val input = """
            class StringTemplateTest {
                private val prop = "value"
                
                fun method(param: String) {
                    val local = "local"
                    val result = "${'$'}prop ${'$'}param ${'$'}local ${'$'}{prop.length}"
                    println(result)
                }
            }
        """.trimIndent()
        
        val result = obfuscateAndGetResult(input)
        assertTrue("prop should be obfuscated", !result.contains("private val prop"))
        assertTrue("param should be obfuscated", !result.contains("param:"))
        assertTrue("local should be obfuscated", !result.contains("val local ="))
        assertTrue("result should be obfuscated", !result.contains("val result ="))
    }
}

