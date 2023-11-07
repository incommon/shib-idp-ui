package edu.internet2.tier.shibboleth.admin.ui

import jp.vmi.selenium.selenese.Main
import jp.vmi.selenium.selenese.Runner
import jp.vmi.selenium.selenese.config.DefaultConfig
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.ActiveProfiles
import spock.lang.Specification
import spock.lang.Unroll

import java.nio.file.Paths

/**
 * When run as one large set, the results vary and in one of either group 2 by set 3 possible OOM.
 * Possible memory leak with chromedriver?
 */
@SpringBootTest(properties = [ 'server.servlet.context-path=${selenium.context-path:}' ], webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = [ShibbolethUiApplication])
@ActiveProfiles(['dev', 'very-dangerous'])
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD, methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
class SeleniumSIDETest extends Specification {
    @LocalServerPort
    int randomPort
    @Value('${selenium.scheme:http}')
    String scheme
    @Value('${selenium.host:localhost}')
    String host
    @Value('${selenium.context-path:}')
    String contextPath


    @Unroll
    def "Test set (bad batch) - #name"() {
        setup:
        System.setProperty("webdriver.http.factory", "jdk-http-client");
        def main = new Main()
        def config = new DefaultConfig([] as String[]).with {
            if (System.properties.getProperty('webdriver.driver')) {
                it.driver = System.properties.getProperty('webdriver.driver')
                if (it.driver == "chrome") {
                    it.addCliArgs('--disable-extensions')
                    // Set window innerWidth to 992+ (outerWidth 1036+) so responsive menus aren't collapsed
                    it.width = "1036"
                }
            } else {
                it.driver = 'remote'
                it.remoteUrl = 'http://selenium-hub:4444/wd/hub'
                it.remoteBrowser = 'firefox'
            }
            if (System.properties.getProperty('selenium.port')) {
                this.setRandomPort("${System.properties.getProperty('selenium.port')}" as int)
            }
            it.baseurl = "${this.scheme}://${this.host}:${this.randomPort}${this.contextPath}"
            if (System.properties.getProperty('webdriver.headless')) {
                it.addCliArgs('--headless')
            }
            if (System.properties.getProperty('webdriver.set.speed')) {
                println("WOO! Setting speed: " + "-set-speed=${System.properties.getProperty('webdriver.set.speed')}")
                it.addCliArgs("-set-speed=${System.properties.getProperty('webdriver.set.speed')}")
            }
            it
        }
        def runner = new Runner()
        runner.varsMap.put('xmlUpload', Paths.get(this.class.getResource('/TestUpload.xml').toURI()).toString())
        runner.varsMap.put('SHIBUI950', Paths.get(this.class.getResource('/SHIBUI-950.xml').toURI()).toString())
        runner.varsMap.put('driver', config.driver)
        main.setupRunner(runner, config, [] as String[])

        expect:
        def result = runner.run(file, this.class.getResourceAsStream(file))
        runner.finish()

        assert result.level.exitCode == 0

        cleanup:
        runner?.getWrappedDriver()?.quit()

        where:
        name                                                                | file
        // These four are inconsistent sometimes one fails, sometimes all, sometimes something in between
        'SHIBUI-1732: Create, use, and delete CEA Long'                     | '/SHIBUI-1732-4.side'
        'SHIBUI-1732: Create, use, and delete CEA Double'                   | '/SHIBUI-1732-5.side'
        'SHIBUI-1732: Create, use, and delete CEA Duration'                 | '/SHIBUI-1732-6.side'
        'SHIBUI-1732: Create, use, and delete CEA Spring Bean'              | '/SHIBUI-1732-7.side'

        'SHIBUI-2116: Verify entity attribute bundle highlights'            | '/SHIBUI-2116.side' // Note that this script WILL NOT PASS in the Selenium IDE due to ${driver} not being set (it is provided by this groovy script).
        'SHIBUI-2380: OIDC metadata source CRUD'                            | '/SHIBUI-2380.side'
        'SHIBUI-1674: Verify metadata provider tooltips'                    | '/SHIBUI-1674-2.side'
        'SHIBUI-2270: Verify property set CRUD'                             | '/SHIBUI-2270-1.side'
        'SHIBUI-2268: Verify Algorithm Filter'                              | '/SHIBUI-2268.side'
        'SHIBUI-2270: Verify full property set'                             | '/SHIBUI-2270-2.side' // This one seems to randomly pass or fail
        'SHIBUI-1334: Verify metadata source versioning'                    | '/SHIBUI-1334-1.side'
        'SHIBUI-1385: Restore a metadata source version'                    | '/SHIBUI-1385-1.side'
        'SHIBUI-1503: User can be deleted'                                  | '/SHIBUI-1503-2.side'
        'SHIBUI-1503: User can be enabled'                                  | '/SHIBUI-1503-3.side'
    }

//    @Unroll
//    def "Test set 1 - #name"() {
//        setup:
//        System.setProperty("webdriver.http.factory", "jdk-http-client");
//        def main = new Main()
//        def config = new DefaultConfig([] as String[]).with {
//            if (System.properties.getProperty('webdriver.driver')) {
//                it.driver = System.properties.getProperty('webdriver.driver')
//                if (it.driver == "chrome") {
//                    it.addCliArgs('--disable-extensions')
//                }
//            } else {
//                it.driver = 'remote'
//                it.remoteUrl = 'http://selenium-hub:4444/wd/hub'
//                it.remoteBrowser = 'firefox'
//            }
//            if (System.properties.getProperty('selenium.port')) {
//                this.setRandomPort("${System.properties.getProperty('selenium.port')}" as int)
//            }
//            if (System.properties.getProperty('selenium.host')) {
//                it.baseurl = "http://${System.properties.getProperty('selenium.host')}:${this.randomPort}${this.contextPath}"
//            } else {
//                it.baseurl = "http://localhost:${this.randomPort}${this.contextPath}"
//            }
//            if (System.properties.getProperty('webdriver.headless')) {
//                it.addCliArgs('--headless')
//            }
//            if (System.properties.getProperty('webdriver.set.speed')) {
//                println("WOO! Setting speed: " + "-set-speed=${System.properties.getProperty('webdriver.set.speed')}")
//                it.addCliArgs("-set-speed=${System.properties.getProperty('webdriver.set.speed')}")
//            }
//            it
//        }
//        def runner = new Runner()
//        runner.varsMap.put('xmlUpload', Paths.get(this.class.getResource('/TestUpload.xml').toURI()).toString())
//        runner.varsMap.put('SHIBUI950', Paths.get(this.class.getResource('/SHIBUI-950.xml').toURI()).toString())
//        runner.varsMap.put('driver', config.driver)
//        main.setupRunner(runner, config, [] as String[])
//
//        expect:
//        def result = runner.run(file, this.class.getResourceAsStream(file))
//        runner.finish()
//
//        assert result.level.exitCode == 0
//
//        cleanup:
//        runner?.getWrappedDriver()?.quit()
//
//        where: // 21 tests (consistently pass)
//        name                                                                | file
//        'SHIBUI-1364: Compare FBHTTPMP with filters'                        | '/SHIBUI-1364-1.side'
//        'SHIBUI-1364: Compare FSMP'                                         | '/SHIBUI-1364-2.side'
//        'SHIBUI-1364: Compare LDMP'                                         | '/SHIBUI-1364-3.side'
//        'SHIBUI-1364: Compare DHTTPMP with filters'                         | '/SHIBUI-1364-4.side'
//        'SHIBUI-1281: Metadata Source Dashboard'                            | '/SHIBUI-1281.side'
//        'SHIBUI-1311: Metadata Provider Dashboard'                          | '/SHIBUI-1311.side'
//        'SHIBUI-950: Metadata Source from XML w/ digest'                    | '/SHIBUI-950.side'
//        'SHIBUI-1352: Create LocalDynamic provider'                         | '/SHIBUI-1352-1.side'
//        'SHIBUI-1352: Create FileSystem provider'                           | '/SHIBUI-1352-2.side'
//        'SHIBUI-1333: Verify metadata source configuration'                 | '/SHIBUI-1333.side'
//        'SHIBUI-1334: Verify metadata provider versioning'                  | '/SHIBUI-1334-2.side'
//        'SHIBUI-1335: Verify File Backed HTTP Metadata Provider Filters'    | '/SHIBUI-1335-1.side'
//        'SHIBUI-1335: Verify Filesystem Metadata Provider'                  | '/SHIBUI-1335-2.side'
//        'SHIBUI-1335: Verify Local Dynamic Metadata Provider'               | '/SHIBUI-1335-3.side'
//        'SHIBUI-1335: Verify Dynamic HTTP Metadata Provider Filters'        | '/SHIBUI-1335-4.side'
//        'SHIBUI-1361: Verify dates display in proper format'                | '/SHIBUI-1361.side' // Note that this script WILL NOT PASS in the Selenium IDE due to it thinking there is a syntax error where there is none.
//        'SHIBUI-1385: Restore a metadata provider version'                  | '/SHIBUI-1385-2.side'
//        'SHIBUI-1391: Regex Validation'                                     | '/SHIBUI-1391.side'
//        'SHIBUI-1407: Metadata source comparison highlights'                | '/SHIBUI-1407-1.side'
//        'SHIBUI-1407: Metadata provider comparison highlights'              | '/SHIBUI-1407-2.side'
//        'SHIBUI-1503: Non-admin can create metadata source'                 | '/SHIBUI-1503-1.side'
//    }
//
//    @Unroll
//    def "Test set 2 - #name"() { // 9 consistently pass
//        setup:
//        System.setProperty("webdriver.http.factory", "jdk-http-client");
//        def main = new Main()
//        def config = new DefaultConfig([] as String[]).with {
//            if (System.properties.getProperty('webdriver.driver')) {
//                it.driver = System.properties.getProperty('webdriver.driver')
//                if (it.driver == "chrome") {
//                    it.addCliArgs('--disable-extensions')
//                }
//            } else {
//                it.driver = 'remote'
//                it.remoteUrl = 'http://selenium-hub:4444/wd/hub'
//                it.remoteBrowser = 'firefox'
//            }
//            if (System.properties.getProperty('selenium.port')) {
//                this.setRandomPort("${System.properties.getProperty('selenium.port')}" as int)
//            }
//            if (System.properties.getProperty('selenium.host')) {
//                it.baseurl = "http://${System.properties.getProperty('selenium.host')}:${this.randomPort}${this.contextPath}"
//            } else {
//                it.baseurl = "http://localhost:${this.randomPort}${this.contextPath}"
//            }
//            if (System.properties.getProperty('webdriver.headless')) {
//                it.addCliArgs('--headless')
//            }
//            if (System.properties.getProperty('webdriver.set.speed')) {
//                println("WOO! Setting speed: " + "-set-speed=${System.properties.getProperty('webdriver.set.speed')}")
//                it.addCliArgs("-set-speed=${System.properties.getProperty('webdriver.set.speed')}")
//            }
//            it
//        }
//        def runner = new Runner()
//        runner.varsMap.put('xmlUpload', Paths.get(this.class.getResource('/TestUpload.xml').toURI()).toString())
//        runner.varsMap.put('SHIBUI950', Paths.get(this.class.getResource('/SHIBUI-950.xml').toURI()).toString())
//        runner.varsMap.put('driver', config.driver)
//        main.setupRunner(runner, config, [] as String[])
//
//        expect:
//        def result = runner.run(file, this.class.getResourceAsStream(file))
//        runner.finish()
//
//        assert result.level.exitCode == 0
//
//        cleanup:
//        runner?.getWrappedDriver()?.quit()
//
//        where:
//        name                                                                | file
//        'SHIBUI-1392: Verify provider with script filter is persistable'    | '/SHIBUI-1392.side'
//        'SHIBUI-1740: Group can be created, edited, deleted'                | '/SHIBUI-1740-1.side'
//        'SHIBUI-1740: Verify dev profile group membership'                  | '/SHIBUI-1740-2.side'
//        'SHIBUI-1740: Verify admin-owned resource not visible to nonadmins' | '/SHIBUI-1740-3.side'
//        'SHIBUI-1740: Verify nonadmin-owned resource visibility'            | '/SHIBUI-1740-4.side'
//        'SHIBUI-1742: Verify enabler role allows enabling'                  | '/SHIBUI-1742-1.side'
//        'SHIBUI-1742: Verify role CRUD operations'                          | '/SHIBUI-1742-2.side'
//        'SHIBUI-1743: Verify group regex CRUD operations'                   | '/SHIBUI-1743-1.side'
//        'SHIBUI-1743: Verify nonadmin group regex validation'               | '/SHIBUI-1743-2.side'
//    }

//    @Unroll
//    def "Test set 3 - #name"() { // 9 consistently pass
//        setup:
//        System.setProperty("webdriver.http.factory", "jdk-http-client");
//        def main = new Main()
//        def config = new DefaultConfig([] as String[]).with {
//            if (System.properties.getProperty('webdriver.driver')) {
//                it.driver = System.properties.getProperty('webdriver.driver')
//                if (it.driver == "chrome") {
//                    it.addCliArgs('--disable-extensions')
//                }
//            } else {
//                it.driver = 'remote'
//                it.remoteUrl = 'http://selenium-hub:4444/wd/hub'
//                it.remoteBrowser = 'firefox'
//            }
//            if (System.properties.getProperty('selenium.port')) {
//                this.setRandomPort("${System.properties.getProperty('selenium.port')}" as int)
//            }
//            if (System.properties.getProperty('selenium.host')) {
//                it.baseurl = "http://${System.properties.getProperty('selenium.host')}:${this.randomPort}${this.contextPath}"
//            } else {
//                it.baseurl = "http://localhost:${this.randomPort}${this.contextPath}"
//            }
//            if (System.properties.getProperty('webdriver.headless')) {
//                it.addCliArgs('--headless')
//            }
//            if (System.properties.getProperty('webdriver.set.speed')) {
//                println("WOO! Setting speed: " + "-set-speed=${System.properties.getProperty('webdriver.set.speed')}")
//                it.addCliArgs("-set-speed=${System.properties.getProperty('webdriver.set.speed')}")
//            }
//            it
//        }
//        def runner = new Runner()
//        runner.varsMap.put('xmlUpload', Paths.get(this.class.getResource('/TestUpload.xml').toURI()).toString())
//        runner.varsMap.put('SHIBUI950', Paths.get(this.class.getResource('/SHIBUI-950.xml').toURI()).toString())
//        runner.varsMap.put('driver', config.driver)
//        main.setupRunner(runner, config, [] as String[])
//
//        expect:
//        def result = runner.run(file, this.class.getResourceAsStream(file))
//        runner.finish()
//
//        assert result.level.exitCode == 0
//
//        cleanup:
//        runner?.getWrappedDriver()?.quit()
//
//        where:
//        name                                                                | file
//        'SHIBUI-1744: Verify attribute bundle CRUD operations'              | '/SHIBUI-1744-1.side'
//        'SHIBUI-1744: Verify attribute bundles in metadata sources'         | '/SHIBUI-1744-2.side'
//        'SHIBUI-1744: Verify attribute bundles in entity attribute filters' | '/SHIBUI-1744-3.side'
//        'SHIBUI-2052: Logged in user & role appear on dashboard'            | '/SHIBUI-2052.side'
//        'SHIBUI-2267: Verify new RPO CRUD'                                  | '/SHIBUI-2267.side'
//        'SHIBUI-1674: Verify metadata source tooltips'                      | '/SHIBUI-1674-1.side'
//        'SHIBUI-1674: Verify advanced menu tooltips'                        | '/SHIBUI-1674-3.side'
//        'SHIBUI-2394: Multiple levels of approval'                          | '/SHIBUI-2394.side'
//        'SHIBUI-2269: Verify XML generation of external filters'            | '/SHIBUI-2269.side' // Leave this as the last test in order to keep the suite running without strange errors.*/
//    }
}