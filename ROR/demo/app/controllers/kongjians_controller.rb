class KongjiansController < ApplicationController
def index
@kongjians = kongjians.all
end
end
