;(function(config) {
    const servedFolders = ['images', 'files'];
    const servedFolder = resource => servedFolders.find(folder => String(resource).endsWith(folder));
    config.module.rules
        .filter(rule => rule.type === 'asset/resource' && Array.isArray(rule.resource))
        .filter(rule => rule.resource.some(servedFolder))
        .forEach(rule => {
            rule.resource
                .filter(servedFolder)
                .forEach(resource => config.module.rules.push({
                    resource,
                    type: 'asset/resource',
                    generator: {
                        filename: `moko/v2/${servedFolder(resource)}/[name][ext]?v=[contenthash:12]`,
                        publicPath: '/',
                        emit: false,
                    },
                }));
            rule.resource = rule.resource.filter(resource => !servedFolder(resource));
        });
})(config);
