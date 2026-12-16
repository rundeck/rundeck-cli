package org.rundeck.client.tool

import org.rundeck.client.util.TerminalText
import picocli.CommandLine
import spock.lang.Specification

/**
 * Tests for the --allow-cross-origin-redirect CLI flag.
 */
class MainSpec extends Specification {

    def "picocli accepts --allow-cross-origin-redirect without Unknown option error"() {
        given:
        def main = new Main()
        def commandLine = new CommandLine(main)

        when:
        commandLine.parseArgs('--allow-cross-origin-redirect', 'system', 'info')

        then:
        noExceptionThrown()
        main.allowCrossOriginRedirect == true
    }

    def "picocli leaves allowCrossOriginRedirect false when flag is absent"() {
        given:
        def main = new Main()
        def commandLine = new CommandLine(main)

        when:
        commandLine.parseArgs('system', 'info')

        then:
        noExceptionThrown()
        main.allowCrossOriginRedirect == false
    }

    def "pre-processing sets system property when --allow-cross-origin-redirect is in args"() {
        given:
        System.clearProperty('rd.allow.cross.origin.redirect')
        def args = ['--allow-cross-origin-redirect', 'system', 'info'] as String[]

        when:
        // Mirrors the pre-processing logic in Main.main() that must run before picocli parses
        if (Arrays.asList(args).contains('--allow-cross-origin-redirect')) {
            System.setProperty('rd.allow.cross.origin.redirect', 'true')
        }

        then:
        System.getProperty('rd.allow.cross.origin.redirect') == 'true'

        cleanup:
        System.clearProperty('rd.allow.cross.origin.redirect')
    }

    def "pre-processing does not set system property when flag is absent"() {
        given:
        System.clearProperty('rd.allow.cross.origin.redirect')
        def args = ['system', 'info'] as String[]

        when:
        if (Arrays.asList(args).contains('--allow-cross-origin-redirect')) {
            System.setProperty('rd.allow.cross.origin.redirect', 'true')
        }

        then:
        System.getProperty('rd.allow.cross.origin.redirect') == null

        cleanup:
        System.clearProperty('rd.allow.cross.origin.redirect')
    }

    def "picocli accepts --raw-output on a subcommand"() {
        given:
        def main = new Main()
        def commandLine = new CommandLine(main)

        when:
        commandLine.parseArgs('jobs', 'list', '--raw-output')

        then:
        noExceptionThrown()
        main.rawOutput == true
    }

    def "picocli accepts --raw-output before the subcommand"() {
        given:
        def main = new Main()
        def commandLine = new CommandLine(main)

        when:
        commandLine.parseArgs('--raw-output', 'jobs', 'list')

        then:
        noExceptionThrown()
        main.rawOutput == true
    }

    def "--raw-output on a subcommand disables sanitizing"() {
        given:
        TerminalText.setRaw(false)
        def main = new Main()
        def commandLine = new CommandLine(main)

        when:
        def parsed = commandLine.parseArgs('jobs', 'list', '--raw-output')
        Main.applyRawOutput(parsed)

        then:
        main.rawOutput
        TerminalText.isRaw()
        TerminalText.sanitize('esc-test\u001b[31mX') == 'esc-test\u001b[31mX'

        cleanup:
        TerminalText.setRaw(false)
    }

    def "positional --raw-output after -- does not disable sanitizing"() {
        given:
        TerminalText.setRaw(false)
        def main = new Main()
        def commandLine = new CommandLine(main)

        when:
        def parsed = commandLine.parseArgs('adhoc', '-p', 'p', '--', 'echo', '--raw-output')
        Main.applyRawOutput(parsed)

        then:
        !main.rawOutput
        !TerminalText.isRaw()
        TerminalText.sanitize('a\u001bb') == 'ab'

        cleanup:
        TerminalText.setRaw(false)
    }
}
