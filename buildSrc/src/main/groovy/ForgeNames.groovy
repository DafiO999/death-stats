import net.fabricmc.mappingio.MappingReader
import net.fabricmc.mappingio.tree.MemoryMappingTree
import net.fabricmc.tinyremapper.IMappingProvider
import net.fabricmc.tinyremapper.OutputConsumerPath
import net.fabricmc.tinyremapper.TinyRemapper
import net.fabricmc.tinyremapper.extension.mixin.MixinExtension
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

import java.util.zip.ZipFile

/**
 * Renames what the mod uses of Minecraft from Mojang's names to the ones Forge up to 1.20.1 runs with, in the classes
 * and in their mixin annotations. Loom does the same for Fabric's names, with the same remapper.
 */
@CacheableTask
abstract class ForgeNames extends DefaultTask {
    @InputFiles @PathSensitive(PathSensitivity.RELATIVE) abstract ConfigurableFileCollection getClasses()
    /** Minecraft with Mojang's names, and its libraries. */
    @Classpath abstract ConfigurableFileCollection getMinecraft()
    /** Loom's mappings from the obfuscated names to Mojang's. */
    @InputFile @PathSensitive(PathSensitivity.NONE) abstract RegularFileProperty getMojangNames()
    /** Forge's MCPConfig, with the mappings from the obfuscated names to Forge's. */
    @InputFile @PathSensitive(PathSensitivity.NONE) abstract RegularFileProperty getMcpConfig()
    /** Forge has used Mojang's class names since 1.17, and its own names only for methods and fields. */
    @Input abstract Property<Boolean> getRenameClasses()
    @OutputDirectory abstract DirectoryProperty getOutput()

    @TaskAction
    void remap() {
        def mojang = new MemoryMappingTree()
        MappingReader.read(mojangNames.get().asFile.toPath(), mojang)
        def forge = new MemoryMappingTree()
        new ZipFile(mcpConfig.get().asFile).withCloseable { zip ->
            zip.getInputStream(zip.getEntry('config/joined.tsrg')).withReader('UTF-8') { MappingReader.read(it, forge) }
        }
        project.delete(output)
        def remapper = TinyRemapper.newRemapper()
                .withMappings(names(mojang, forge, renameClasses.get()))
                .extension(new MixinExtension())
                .build()
        try {
            new OutputConsumerPath.Builder(output.get().asFile.toPath()).assumeArchive(false).build().withCloseable { result ->
                remapper.readClassPath(minecraft.files*.toPath() as java.nio.file.Path[])
                remapper.readInputs(classes.files.findAll { it.exists() }*.toPath() as java.nio.file.Path[])
                remapper.apply(result)
            }
        } finally {
            remapper.finish()
        }
    }

    private static IMappingProvider names(MemoryMappingTree mojang, MemoryMappingTree forge, boolean renameClasses) {
        int named = mojang.getNamespaceId('named')
        return { IMappingProvider.MappingAcceptor names ->
            mojang.classes.each { type ->
                def forgeType = forge.getClass(type.srcName)
                if (forgeType == null) return
                String owner = type.getName(named)
                if (renameClasses) names.acceptClass(owner, forgeType.getDstName(0))
                // Loom's mappings leave out the names that were never obfuscated, but Forge renamed those too.
                forgeType.methods.each { method ->
                    String name = type.getMethod(method.srcName, method.srcDesc)?.getName(named) ?: method.srcName
                    names.acceptMethod(new IMappingProvider.Member(owner, name, mojang.mapDesc(method.srcDesc, named)), method.getDstName(0))
                }
                type.fields.each { field ->
                    String name = forgeType.getField(field.srcName, null)?.getDstName(0)
                    if (name) names.acceptField(new IMappingProvider.Member(owner, field.getName(named), field.getDesc(named)), name)
                }
            }
        } as IMappingProvider
    }
}
