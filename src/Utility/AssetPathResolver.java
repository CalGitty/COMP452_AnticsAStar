package Utility;

import java.nio.file.Files;
import java.nio.file.Path;

// Utility that centralizes the working-directory / parent search logic for assets.
public final class AssetPathResolver
{
    private AssetPathResolver()
    {
    }

    // Get an assets path relative to the working directory or its parent on the current machine.
    // The relative path is checked against the current working directory first.
    public static Path resolve(Path relative)
    {
        if (relative == null)
        {
            return null;
        }

        Path cwd = Path.of(System.getProperty("user.dir"));
        Path direct = cwd.resolve(relative);
        if (Files.exists(direct))
        {
            return direct;
        }

        Path parent = cwd.getParent();
        if (parent != null)
        {
            Path parentResolved = parent.resolve(relative);
            if (Files.exists(parentResolved))
            {
                return parentResolved;
            }
        }
        return null;
    }
}
